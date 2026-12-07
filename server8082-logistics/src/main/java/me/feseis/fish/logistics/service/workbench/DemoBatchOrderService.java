package me.feseis.fish.logistics.service.workbench;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.service.WaybillService;
import me.feseis.fish.logistics.vo.demo.BatchOrderRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateRespVO;
import org.springframework.stereotype.Service;

/**
 * 工作台演示数据：以当前管理员账号连续下单并立即模拟支付。
 * 数据快照参考 FF261207000001（临平线）与 FF261207000071（西湖线）；
 * 单笔失败只记录明细，不回滚已成功的单。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DemoBatchOrderService {

    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int PAY_STATUS_PAID = 2;
    private static final int MAX_COUNT = 30;

    /** 临平线：收件 330113 临平区，落入杭州拱墅营业网点 HZ-GS。 */
    public static final String ROUTE_LINPING = "LINPING";
    /** 拱墅线：收件 330105 拱墅区，同样落入 HZ-GS。 */
    public static final String ROUTE_GONGSHU = "GONGSHU";
    /** 西湖线：收件 330106，落入杭州西湖营业网点 HZ-XH。 */
    public static final String ROUTE_XIHU = "XIHU";

    private final WaybillService waybillService;
    private final PaymentClient paymentClient;

    public BatchOrderRespVO batchCreate(String accountId, String phone, String name, int count,
                                        String route) {
        if (count < 1 || count > MAX_COUNT) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "下单数量须在 1–30 之间");
        }
        String normalizedRoute = normalizeRoute(route);
        List<BatchOrderRespVO.Item> items = new ArrayList<>();
        List<BatchOrderRespVO.Failure> failures = new ArrayList<>();
        for (int index = 1; index <= count; index++) {
            String stage = "下单";
            String waybillNo = null;
            try {
                WaybillCreateRespVO created = waybillService.create(
                        accountId, phone, name, null, referenceRequest(phone, normalizedRoute));
                waybillNo = created.waybillNo();

                stage = "查询支付单";
                PaymentClient.PaymentBrief pending = paymentClient.findPendingMockOrder(
                        BIZ_TYPE_WAYBILL, created.waybillId());
                if (pending == null) {
                    throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE, "未找到待支付单");
                }

                stage = "模拟支付";
                PaymentClient.PaymentBrief paid = paymentClient.mockPay(pending.paymentId());
                if (!Integer.valueOf(PAY_STATUS_PAID).equals(paid.status())) {
                    throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE,
                            "模拟支付未成功，status=" + paid.status());
                }
                items.add(new BatchOrderRespVO.Item(index, created.waybillId(), created.waybillNo(),
                        paid.paymentNo(), paid.amount(), paid.status()));
            } catch (RuntimeException e) {
                log.warn("批量下单第 {} 单失败 stage={} waybillNo={}",
                        index, stage, waybillNo, e);
                failures.add(new BatchOrderRespVO.Failure(index, waybillNo, stage,
                        e.getMessage() == null ? "执行失败" : e.getMessage()));
            }
        }
        return new BatchOrderRespVO(count, items.size(), items, failures);
    }

    /** 路线展示名，供前端与审计使用；未知路线按默认临平线处理。 */
    public static String describeRoute(String route) {
        return switch (normalizeRoute(route)) {
            case ROUTE_GONGSHU -> "拱墅线（HZ-GS）";
            case ROUTE_XIHU -> "西湖线（HZ-XH）";
            default -> "临平线（HZ-GS）";
        };
    }

    private static String normalizeRoute(String route) {
        if (route == null || route.isBlank()) {
            return ROUTE_LINPING;
        }
        String value = route.trim().toUpperCase(Locale.ROOT);
        if (ROUTE_LINPING.equals(value) || ROUTE_GONGSHU.equals(value)
                || ROUTE_XIHU.equals(value)) {
            return value;
        }
        throw BizException.of(ErrorCode.INVALID_PARAM, "未知的演示路线：" + route);
    }

    /** 三条路线共用寄件段；寄件手机号取当前管理员账号。 */
    private static WaybillCreateReqVO referenceRequest(String phone, String route) {
        WaybillCreateReqVO.AddressSnapshot sender = new WaybillCreateReqVO.AddressSnapshot(
                "屈志飞", phone, "350211", "福建省", "厦门市", "集美区",
                "0", "B0LUOMCBYL", "衡中教育综合体",
                new BigDecimal("118.041125"), new BigDecimal("24.560025"));
        if (ROUTE_XIHU.equals(route)) {
            // 参考 FF261207000071：面包 1kg + 基础保障，运费 12 + 保费 3
            return new WaybillCreateReqVO(sender,
                    new WaybillCreateReqVO.AddressSnapshot(
                            "屈志飞", "18358167372", "330106", "浙江省", "杭州市", "西湖区",
                            "0", "B023B16A7E", "西湖区商业局宿舍",
                            new BigDecimal("120.141373"), new BigDecimal("30.270445")),
                    "面包", 2, new BigDecimal("1.000"), 1L, 1, 1, null);
        }
        if (ROUTE_GONGSHU.equals(route)) {
            // 参照临平线，仅把收件段换到拱墅区；地址取地址库中的杭州新天地
            return new WaybillCreateReqVO(sender,
                    new WaybillCreateReqVO.AddressSnapshot(
                            "屈志飞", "18358167372", "330105", "浙江省", "杭州市", "拱墅区",
                            "0", "B0FFJUQM7Z", "杭州新天地",
                            new BigDecimal("120.182121"), new BigDecimal("30.324435")),
                    "鼠标", 3, new BigDecimal("0.050"), null, 1, 1, null);
        }
        // 参考 FF261207000001：鼠标 0.05kg，无保障
        return new WaybillCreateReqVO(sender,
                new WaybillCreateReqVO.AddressSnapshot(
                        "屈志飞", "18358167372", "330113", "浙江省", "杭州市", "临平区",
                        "145栋", "B023B13HV8", "梅林小区",
                        new BigDecimal("120.250612"), new BigDecimal("30.424134")),
                "鼠标", 3, new BigDecimal("0.050"), null, 1, 1, null);
    }
}
