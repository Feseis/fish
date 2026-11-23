package me.feseis.fish.logistics.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.support.WaybillNoGenerator;
import me.feseis.fish.logistics.vo.price.PriceQuoteReqVO;
import me.feseis.fish.logistics.vo.price.PriceQuoteRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillTraceRespVO;
import me.feseis.fish.logistics.enums.WaybillListTab;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.RoutingMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 下单：超区校验 → 计费 → 生成运单号 → 落库。不写支付单，不写首条轨迹。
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
    private static final int BIZ_TYPE_WAYBILL = 1;

    private static final int PICKUP_CODE_BOUND = 1_000_000;
    private static final int PICKUP_CODE_MAX_ATTEMPTS = 5;
    private static final SecureRandom PICKUP_CODE_RANDOM = new SecureRandom();

    private final RoutingMapper routingMapper;
    private final WaybillMapper waybillMapper;
    private final PriceQuoteService priceQuoteService;
    private final WaybillNoGenerator waybillNoGenerator;
    private final StaffGuard staffGuard;
    private final WaybillTraceService waybillTraceService;
    private final PaymentClient paymentClient;

    @Transactional
    public WaybillCreateRespVO create(String accountId, String accountPhone, String accountName,
                                      String accountNickname, WaybillCreateReqVO req) {
        routingMapper.findCoveringSiteId(req.sender().adcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "寄件地址 " + req.sender().adcode() + " 暂无网点覆盖"));
        routingMapper.findCoveringSiteId(req.receiver().adcode())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_AREA_UNCOVERED,
                        "收件地址 " + req.receiver().adcode() + " 暂无网点覆盖"));

        PriceQuoteRespVO quote = priceQuoteService.quote(new PriceQuoteReqVO(
                req.sender().adcode(), req.receiver().adcode(),
                req.itemWeight(), req.declaredValue()));

        String waybillId = UUID.randomUUID().toString();
        String waybillNo = waybillNoGenerator.next();

        WaybillRow row = new WaybillRow();
        row.setWaybillId(waybillId);
        row.setWaybillNo(waybillNo);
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
        row.setDeclaredValue(req.declaredValue());

        row.setFreightAmount(quote.freightAmount());
        row.setInsuredFee(quote.insuredFee());
        row.setTotalAmount(quote.totalAmount());
        row.setPriceRuleId(quote.priceRuleId());
        row.setInsuranceRuleId(quote.insuranceRuleId());
        row.setPayMethod(req.payMethod());
        row.setPayStatus(Integer.valueOf(PAY_METHOD_PREPAID).equals(req.payMethod())
                ? PAY_STATUS_UNPAID : PAY_STATUS_NOT_REQUIRED);

        row.setStatus(STATUS_PENDING_PICKUP);
        row.setRemark(req.remark());

        waybillMapper.insert(row);

        if (Integer.valueOf(PAY_METHOD_PREPAID).equals(req.payMethod())) {
            int payChannel = req.payChannel() == null ? PAY_CHANNEL_MOCK : req.payChannel();
            paymentClient.createOrder(BIZ_TYPE_WAYBILL, waybillId, quote.totalAmount(),
                    payChannel, PAY_METHOD_PREPAID, accountId, req.sender().phone());
        }

        WaybillRow saved = waybillMapper.findOwned(waybillId, accountId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));

        return new WaybillCreateRespVO(
                waybillId,
                waybillNo,
                STATUS_PENDING_PICKUP,
                quote.freightRelationId(),
                quote.priceRuleId(),
                quote.insuranceRuleId(),
                quote.freightAmount(),
                quote.insuredFee(),
                quote.totalAmount(),
                saved.getCreatedAt());
    }

    /** 支付成功回写：来源为 payment 的 outbox 投递，条件更新保证幂等；首次成功时生成发货码。 */
    @Transactional
    public void markPaid(String waybillId) {
        if (waybillMapper.markPaid(waybillId) != 1) {
            return;
        }
        for (int attempt = 0; attempt < PICKUP_CODE_MAX_ATTEMPTS; attempt++) {
            String code = String.format("%06d", PICKUP_CODE_RANDOM.nextInt(PICKUP_CODE_BOUND));
            try {
                waybillMapper.updatePickupCode(waybillId, code);
                return;
            } catch (DuplicateKeyException ignored) {
                // 6 位码撞车，重新生成
            }
        }
        throw BizException.of(ErrorCode.INTERNAL, "发货码生成失败，请重试");
    }

    public WaybillDetailRespVO detail(String accountId, String accountPhone, String waybillId) {
        WaybillRow row = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        boolean owner = accountId.equals(row.getAuthAccountId());
        boolean receiver = accountPhone != null && !accountPhone.isBlank()
                && accountPhone.equals(row.getReceiverPhone());
        if (!owner && !receiver && !staffGuard.isOnDuty(accountId)) {
            throw BizException.of(ErrorCode.WAYBILL_NOT_FOUND);
        }
        return toDetail(row, owner ? row.getPickupCode() : null, owner);
    }

    public List<WaybillDetailRespVO> list(String accountId, String accountPhone,
                                          int page, int size, String tab) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        WaybillListTab filter = WaybillListTab.from(tab);
        return waybillMapper.listByAccountOrReceiver(accountId, accountPhone,
                        filter.statuses(), filter.payStatuses(), filter.ownerOnly(),
                        (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(row -> toDetail(row, null, accountId.equals(row.getAuthAccountId())))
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
        return new WaybillDetailRespVO(
                row.getWaybillId(),
                row.getWaybillNo(),
                row.getStatus(),
                statusName(row.getStatus()),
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
                row.getDeclaredValue(),
                row.getFreightAmount(),
                row.getInsuredFee(),
                row.getTotalAmount(),
                row.getPayMethod(),
                row.getRemark(),
                row.getPickedAt(),
                row.getDeliveredAt(),
                row.getCreatedAt(),
                pickupCode,
                owner);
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

    private static String statusName(Integer status) {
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
            case 6:
                return "已取消";
            case 7:
                return "异常";
            case 8:
                return "退回中";
            case 9:
                return "已退回";
            case 10:
                return "已入站";
            default:
                return "未知";
        }
    }
}
