package me.feseis.fish.logistics.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.mapper.model.InsuranceProductRow;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.support.WaybillNoGenerator;
import me.feseis.fish.logistics.vo.insurance.WaybillInsuranceVO;
import me.feseis.fish.logistics.vo.price.PriceQuoteReqVO;
import me.feseis.fish.logistics.vo.price.PriceQuoteRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillTraceRespVO;
import me.feseis.fish.logistics.vo.claim.ClaimCoverageInfo;
import me.feseis.fish.logistics.enums.WaybillListTab;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillExceptionMapper;
import me.feseis.fish.logistics.mapper.WaybillInsuranceMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.WaybillExceptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 下单：超区校验 → 计费 → 生成运单号 → 本地短事务落库 → 事务外建支付单。
 * 支付单不在数据库事务内创建，避免网络调用长期持有连接与行锁。
 */
@Service
@RequiredArgsConstructor
public class WaybillService {

    private static final int STATUS_PENDING_PICKUP = 1;
    private static final int MAX_PAGE_SIZE = 50;

    private static final int PAY_METHOD_PREPAID = 1;
    private static final int PAY_CHANNEL_MOCK = 1;
    private static final int PAY_STATUS_UNPAID = 0;
    private static final int PAY_STATUS_NOT_REQUIRED = 2;
    /** 已退款：取消/退回触发支付侧退款完成后的快照。 */
    private static final int PAY_STATUS_REFUNDED = 3;
    private static final int BIZ_TYPE_WAYBILL = 1;

    private static final int STATUS_SIGNED = 5;
    private static final int EXCEPTION_REASON_COLLECT_TIMEOUT = 8;
    private static final int OP_SYSTEM = 1;
    private static final int TRACE_EXCEPTION = 7;
    /** 用户支付窗口；与 payment 的 USER_PAY_TTL 保持一致。 */
    private static final int USER_PAY_MINUTES = 30;

    private static final int PICKUP_CODE_BOUND = 1_000_000;
    private static final int PICKUP_CODE_MAX_ATTEMPTS = 5;
    private static final int RECEIVER_CODE_MAX_ATTEMPTS = 5;
    private static final SecureRandom PICKUP_CODE_RANDOM = new SecureRandom();
    private static final ClaimCoverageInfo NO_CLAIM_INFO =
            new ClaimCoverageInfo(false, 0, null, List.of());

    private final RoutingMapper routingMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final PriceQuoteService priceQuoteService;
    private final InsuranceService insuranceService;
    private final WaybillNoGenerator waybillNoGenerator;
    private final StaffGuard staffGuard;
    private final WaybillTraceService waybillTraceService;
    private final PaymentClient paymentClient;
    private final WaybillExceptionMapper waybillExceptionMapper;
    private final WaybillInsuranceMapper waybillInsuranceMapper;
    private final WaybillStateMachine stateMachine;
    private final ClaimService claimService;
    private final TransactionTemplate transactionTemplate;

    public WaybillCreateRespVO create(String accountId, String accountPhone, String accountName,
                                      String accountNickname, WaybillCreateReqVO req) {
        if (paymentClient.hasArrears(firstNonBlank(accountPhone, req.sender().phone()))) {
            throw BizException.of(ErrorCode.PAYMENT_REQUIRED, "存在未结清欠费，请先结清");
        }
        routingMapper.findCoveringSiteId(req.sender().adcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "寄件地址 " + req.sender().adcode() + " 暂无网点覆盖"));
        routingMapper.findCoveringSiteId(req.receiver().adcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "收件地址 " + req.receiver().adcode() + " 暂无网点覆盖"));

        PriceQuoteRespVO quote = priceQuoteService.quote(new PriceQuoteReqVO(
                req.sender().adcode(), req.receiver().adcode(), req.itemWeight()));

        InsuranceProductRow insuranceProduct = req.insuranceProductId() == null
                ? null : insuranceService.requireEnabled(req.insuranceProductId());
        BigDecimal totalAmount = insuranceProduct == null
                ? quote.freightAmount()
                : quote.freightAmount().add(insuranceProduct.getPremiumAmount());

        String waybillId = UUID.randomUUID().toString();

        WaybillRow row = new WaybillRow();
        row.setWaybillId(waybillId);
        row.setAuthAccountId(accountId);

        row.setSenderName(firstNonBlank(accountName, accountNickname, req.sender().name()));
        row.setSenderPhone(firstNonBlank(accountPhone, req.sender().phone()));
        row.setSenderProvince(req.sender().province());
        row.setSenderCity(req.sender().city());
        row.setSenderDistrict(req.sender().district());
        row.setSenderDetailAddr(req.sender().detailAddr());
        row.setSenderAdcode(req.sender().adcode());
        row.setSenderPoiId(req.sender().poiId());
        row.setSenderPoiName(req.sender().poiName());
        row.setSenderLng(req.sender().lng());
        row.setSenderLat(req.sender().lat());

        row.setReceiverName(req.receiver().name());
        row.setReceiverPhone(req.receiver().phone());
        row.setReceiverProvince(req.receiver().province());
        row.setReceiverCity(req.receiver().city());
        row.setReceiverDistrict(req.receiver().district());
        row.setReceiverDetailAddr(req.receiver().detailAddr());
        row.setReceiverAdcode(req.receiver().adcode());
        row.setReceiverPoiId(req.receiver().poiId());
        row.setReceiverPoiName(req.receiver().poiName());
        row.setReceiverLng(req.receiver().lng());
        row.setReceiverLat(req.receiver().lat());

        row.setItemName(req.itemName());
        row.setItemCategoryId(req.itemCategoryId());
        row.setItemWeight(req.itemWeight());

        row.setFreightAmount(quote.freightAmount());
        row.setTotalAmount(totalAmount);
        row.setPriceRuleId(quote.priceRuleId());
        row.setPayMethod(req.payMethod());
        row.setPayStatus(Integer.valueOf(PAY_METHOD_PREPAID).equals(req.payMethod())
                ? PAY_STATUS_UNPAID : PAY_STATUS_NOT_REQUIRED);

        row.setStatus(STATUS_PENDING_PICKUP);
        row.setRemark(req.remark());

        LocalWaybill local = transactionTemplate.execute(tx -> {
            // 取号器要求在外层事务内执行，取号与插入同成同败
            row.setWaybillNo(waybillNoGenerator.next());
            waybillMapper.insert(row);
            WaybillInsuranceVO insurance = insuranceProduct == null ? null
                    : insuranceService.insure(waybillId, insuranceProduct, LocalDateTime.now());
            WaybillRow saved = waybillMapper.findOwned(waybillId, accountId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
            return new LocalWaybill(insurance, saved.getCreatedAt());
        });

        if (Integer.valueOf(PAY_METHOD_PREPAID).equals(req.payMethod())) {
            int payChannel = req.payChannel() == null ? PAY_CHANNEL_MOCK : req.payChannel();
            try {
                paymentClient.createOrder(BIZ_TYPE_WAYBILL, waybillId, totalAmount,
                        payChannel, PAY_METHOD_PREPAID, accountId, req.sender().phone());
            } catch (RuntimeException e) {
                // 支付单建失败：回滚已提交的运单，避免留下无法支付的孤儿单
                try {
                    transactionTemplate.executeWithoutResult(tx -> {
                        waybillInsuranceMapper.deleteByWaybillId(waybillId);
                        waybillMapper.deleteById(waybillId);
                    });
                } catch (RuntimeException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
                throw e;
            }
        }

        return new WaybillCreateRespVO(
                waybillId,
                row.getWaybillNo(),
                STATUS_PENDING_PICKUP,
                quote.freightRelationId(),
                quote.priceRuleId(),
                quote.freightAmount(),
                local.insurance(),
                totalAmount,
                local.createdAt());
    }

    /** 退款完成回写：pay_status 置 3，重复调用不再覆盖。 */
    public void markRefunded(String waybillId) {
        waybillMapper.updatePayStatus(waybillId, PAY_STATUS_REFUNDED);
    }

    /**
     * 到付超时未付登记异常：系统操作，写异常记录与轨迹。
     * 已签收或已处于异常时直接跳过，保证事件重复投递幂等。
     */
    public void markCollectTimeout(String waybillId) {
        transactionTemplate.executeWithoutResult(tx -> {
            WaybillRow waybill = waybillMapper.findByIdForUpdate(waybillId).orElse(null);
            int bizStatus = waybill == null || waybill.getBizStatus() == null
                    ? 0 : waybill.getBizStatus();
            if (waybill == null
                    || bizStatus != 0
                    || Integer.valueOf(STATUS_SIGNED).equals(waybill.getStatus())
                    || Integer.valueOf(1).equals(waybill.getExceptionStatus())) {
                return;
            }
            WaybillState to = stateMachine.fire(waybill, WaybillEvent.EXCEPTION_MARK);

            WaybillExceptionRow row = new WaybillExceptionRow();
            row.setWaybillExceptionId(UUID.randomUUID().toString());
            row.setWaybillId(waybillId);
            row.setExceptionReasonId(EXCEPTION_REASON_COLLECT_TIMEOUT);
            row.setExceptionRemark("到付超时未付");
            row.setOperatorType(OP_SYSTEM);
            row.setOperatorId(null);
            row.setOperatorName("系统");
            row.setStatusBefore(to.status());
            waybillExceptionMapper.insert(row);

            waybillTraceService.write(waybillId, OP_SYSTEM, null, "系统",
                    TRACE_EXCEPTION, to, null, LocalDateTime.now());
        });
    }

    /** 本地短事务产物，支付单在事务提交后再创建。 */
    private record LocalWaybill(WaybillInsuranceVO insurance, LocalDateTime createdAt) {
    }

    /** 支付成功回写：来源为 payment 的 outbox 投递，条件更新保证幂等；首次成功时生成发货码与收件码。 */
    @Transactional
    public void markPaid(String waybillId) {
        if (waybillMapper.markPaid(waybillId) != 1) {
            return;
        }
        boolean pickupGenerated = false;
        for (int attempt = 0; attempt < PICKUP_CODE_MAX_ATTEMPTS; attempt++) {
            String code = String.format(Locale.ROOT, "%06d", PICKUP_CODE_RANDOM.nextInt(PICKUP_CODE_BOUND));
            try {
                waybillMapper.updatePickupCode(waybillId, code);
                pickupGenerated = true;
                break;
            } catch (DuplicateKeyException ignored) {
                // 6 位码撞车，重新生成
            }
        }
        if (!pickupGenerated) {
            throw BizException.of(ErrorCode.INTERNAL, "发货码生成失败，请重试");
        }
        // 收件码只随寄付支付成功生成一次，到付 pay_status=2 不会进入本方法
        for (int attempt = 0; attempt < RECEIVER_CODE_MAX_ATTEMPTS; attempt++) {
            String code = String.format(Locale.ROOT, "%06d", PICKUP_CODE_RANDOM.nextInt(PICKUP_CODE_BOUND));
            try {
                if (waybillMapper.updateReceiverCode(waybillId, code) == 1) {
                    return;
                }
            } catch (DuplicateKeyException ignored) {
                // 与已有收件码撞车，重新生成
            }
            WaybillRow current = waybillMapper.findById(waybillId).orElse(null);
            if (current != null && current.getReceiverCode() != null) {
                return;
            }
        }
        throw BizException.of(ErrorCode.INTERNAL, "收件码生成失败，请重试");
    }

    public WaybillDetailRespVO detail(String accountId, String accountPhone, String waybillId) {
        WaybillRow row = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        boolean owner = accountId.equals(row.getAuthAccountId());
        boolean receiver = accountPhone != null && !accountPhone.isBlank()
                && accountPhone.equals(row.getReceiverPhone());
        boolean staff = staffGuard.isOnDuty(accountId);
        if (!owner && !receiver && !staff) {
            throw BizException.of(ErrorCode.WAYBILL_NOT_FOUND);
        }
        boolean receiverVisible = receiver
                && (Integer.valueOf(10).equals(row.getStatus())
                || Integer.valueOf(4).equals(row.getStatus()));
        String receiverCode = owner || receiverVisible ? row.getReceiverCode() : null;
        WaybillInsuranceVO insurance = insuranceService.findByWaybillId(waybillId).orElse(null);
        Integer exceptionReasonId = waybillExceptionMapper.findLatestByWaybillId(waybillId)
                .map(WaybillExceptionRow::getExceptionReasonId).orElse(null);
        ClaimCoverageInfo claimInfo = owner
                ? claimService.claimCoverageInfo(row) : NO_CLAIM_INFO;
        return toDetail(row, insurance, owner ? row.getPickupCode() : null, receiverCode, owner,
                waybillCancelMapper.countPending(waybillId) > 0, exceptionReasonId, claimInfo);
    }

    public List<WaybillDetailRespVO> list(String accountId, String accountPhone,
                                          int page, int size, String tab, String scope,
                                          String keyword) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        WaybillListTab filter = WaybillListTab.from(tab);
        String normalizedScope = scope == null || scope.isBlank()
                ? "all" : scope.trim().toLowerCase(Locale.ROOT);
        boolean sentOnly;
        boolean receivedOnly;
        switch (normalizedScope) {
            case "all" -> {
                sentOnly = false;
                receivedOnly = false;
            }
            case "sent" -> {
                sentOnly = true;
                receivedOnly = false;
            }
            case "received" -> {
                sentOnly = false;
                receivedOnly = true;
            }
            default -> throw BizException.of(ErrorCode.INVALID_PARAM, "未知的订单范围");
        }
        java.time.LocalDateTime unpaidDeadline = java.time.LocalDateTime.now()
                .minusMinutes(USER_PAY_MINUTES);
        String filterKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<WaybillRow> rows = waybillMapper.listByAccountOrReceiver(accountId, accountPhone,
                filter.statuses(), filter.payStatuses(), filter.mode(), filter.ownerOnly(),
                sentOnly, receivedOnly, filterKeyword, unpaidDeadline,
                (safePage - 1) * safeSize, safeSize);
        if (rows.isEmpty()) {
            return List.of();
        }
        List<String> waybillIds = rows.stream().map(WaybillRow::getWaybillId).toList();
        java.util.Set<String> pendingIds = new java.util.HashSet<>(
                waybillCancelMapper.findPendingWaybillIds(waybillIds));
        return rows.stream()
                .map(row -> toDetail(row, null, accountId.equals(row.getAuthAccountId()),
                        pendingIds.contains(row.getWaybillId())))
                .toList();
    }

    /** 轨迹查询：运单归属人、收件人或在职员工可见。 */
    public List<WaybillTraceRespVO> trace(String accountId, String accountPhone, String waybillId) {
        WaybillRow row = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        boolean owner = accountId.equals(row.getAuthAccountId());
        boolean receiver = accountPhone != null && !accountPhone.isBlank()
                && accountPhone.equals(row.getReceiverPhone());
        if (!owner && !receiver && !staffGuard.isOnDuty(accountId)) {
            throw BizException.of(ErrorCode.WAYBILL_NOT_FOUND);
        }
        return waybillTraceService.list(waybillId).stream()
                .map(t -> new WaybillTraceRespVO(
                        t.getWaybillTraceId(),
                        t.getTraceActionId(),
                        t.getActionName(),
                        t.getStatusAfter(),
                        t.getOperatorType(),
                        t.getOperatorName(),
                        t.getOccurredAt(),
                        t.getSiteCode(),
                        t.getSiteName()))
                .toList();
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, String pickupCode, boolean owner) {
        return toDetail(row, null, pickupCode, owner, false);
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, String pickupCode, boolean owner,
                                        boolean cancelPending) {
        return toDetail(row, null, pickupCode, owner, cancelPending);
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, WaybillInsuranceVO insurance,
                                        String pickupCode, boolean owner,
                                        boolean cancelPending) {
        return toDetail(row, insurance, pickupCode, null, owner, cancelPending);
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, WaybillInsuranceVO insurance,
                                        String pickupCode, String receiverCode, boolean owner,
                                        boolean cancelPending) {
        return toDetail(row, insurance, pickupCode, receiverCode, owner, cancelPending,
                null, NO_CLAIM_INFO);
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, WaybillInsuranceVO insurance,
                                        String pickupCode, String receiverCode, boolean owner,
                                        boolean cancelPending, Integer exceptionReasonId) {
        return toDetail(row, insurance, pickupCode, receiverCode, owner, cancelPending,
                exceptionReasonId, NO_CLAIM_INFO);
    }

    static WaybillDetailRespVO toDetail(WaybillRow row, WaybillInsuranceVO insurance,
                                        String pickupCode, String receiverCode, boolean owner,
                                        boolean cancelPending, Integer exceptionReasonId,
                                        ClaimCoverageInfo claimInfo) {
        return new WaybillDetailRespVO(
                row.getWaybillId(),
                row.getWaybillNo(),
                row.getStatus(),
                displayStatusName(row),
                statusName(row.getStatus()),
                row.getBizStatus() == null ? 0 : row.getBizStatus(),
                bizStatusName(row.getBizStatus()),
                row.getExceptionStatus() == null ? 0 : row.getExceptionStatus(),
                exceptionReasonId,
                row.getRouteDirection() == null ? 1 : row.getRouteDirection(),
                row.getPayStatus(),
                new WaybillDetailRespVO.AddressView(
                        row.getSenderName(), row.getSenderPhone(), row.getSenderAdcode(),
                        row.getSenderProvince(), row.getSenderCity(), row.getSenderDistrict(),
                        row.getSenderDetailAddr(), row.getSenderPoiName(),
                        row.getSenderLng(), row.getSenderLat()),
                new WaybillDetailRespVO.AddressView(
                        row.getReceiverName(), row.getReceiverPhone(), row.getReceiverAdcode(),
                        row.getReceiverProvince(), row.getReceiverCity(), row.getReceiverDistrict(),
                        row.getReceiverDetailAddr(), row.getReceiverPoiName(),
                        row.getReceiverLng(), row.getReceiverLat()),
                row.getItemName(),
                row.getItemCategoryId(),
                row.getItemWeight(),
                insurance,
                row.getFreightAmount(),
                row.getTotalAmount(),
                row.getPayMethod(),
                row.getRemark(),
                row.getPickedAt(),
                row.getDeliveredAt(),
                row.getCreatedAt(),
                pickupCode,
                receiverCode,
                cancelPending,
                owner,
                payable(row),
                claimInfo != null && claimInfo.claimable(),
                claimInfo == null ? null : claimInfo.coverageSource(),
                claimInfo == null ? null : claimInfo.coverageLimit());
    }

    /** 30 分钟用户支付窗口内、未支付且未取消/异常时才允许支付。 */
    private static boolean payable(WaybillRow row) {
        if (!Integer.valueOf(STATUS_PENDING_PICKUP).equals(row.getStatus())
                || !Integer.valueOf(PAY_STATUS_UNPAID).equals(row.getPayStatus())) {
            return false;
        }
        if (row.getBizStatus() != null && row.getBizStatus() != 0) {
            return false;
        }
        if (Integer.valueOf(1).equals(row.getExceptionStatus())) {
            return false;
        }
        return row.getCreatedAt() != null
                && row.getCreatedAt().plusMinutes(USER_PAY_MINUTES)
                .isAfter(java.time.LocalDateTime.now());
    }

    /** 账号绑定优先，账号资料为空时回退到请求值。 */
    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    /** 纯运输阶段名，供内部接口与 transportStatusName 使用。 */
    public static String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "待揽收";
            case 2:
                return "已揽收";
            case 3:
                return "运输中";
            case 4:
                return "派送中";
            case 5:
                return "已签收";
            case 10:
                return "已入站";
            default:
                return "未知";
        }
    }

    /** 显示名：异常 > 已取消/退回中/已退回 > 支付确认中 > 待支付 > 运输阶段。 */
    static String displayStatusName(WaybillRow row) {
        if (Integer.valueOf(1).equals(row.getExceptionStatus())) {
            return "异常";
        }
        Integer bizStatus = row.getBizStatus();
        if (Integer.valueOf(1).equals(bizStatus)) {
            return "已取消";
        }
        if (Integer.valueOf(2).equals(bizStatus)) {
            return "退回中";
        }
        if (Integer.valueOf(3).equals(bizStatus)) {
            return "已退回";
        }
        if (Integer.valueOf(1).equals(row.getStatus())
                && Integer.valueOf(0).equals(row.getPayStatus())) {
            if (row.getCreatedAt() != null
                    && !row.getCreatedAt().plusMinutes(USER_PAY_MINUTES)
                    .isAfter(java.time.LocalDateTime.now())) {
                return "支付确认中";
            }
            return "待支付";
        }
        return statusName(row.getStatus());
    }

    static String bizStatusName(Integer bizStatus) {
        if (Integer.valueOf(1).equals(bizStatus)) {
            return "已取消";
        }
        if (Integer.valueOf(2).equals(bizStatus)) {
            return "退回中";
        }
        if (Integer.valueOf(3).equals(bizStatus)) {
            return "已退回";
        }
        return "正常";
    }
}
