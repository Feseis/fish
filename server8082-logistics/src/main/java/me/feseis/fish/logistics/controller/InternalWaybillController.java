package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.service.WaybillCancelService;
import me.feseis.fish.logistics.service.WaybillService;
import me.feseis.fish.logistics.vo.waybill.WaybillCollectTimeoutReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPaidReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPaymentTimeoutReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillRefundDoneReqVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：支付成功后回写运单支付状态。当前不鉴权，内部令牌另行接入。
 */
@RestController
@RequiredArgsConstructor
public class InternalWaybillController {

    private static final String PAID = "/logistics/internal/waybills/paid";
    private static final String PAYMENT_TIMEOUT =
            "/logistics/internal/waybills/payment-timeout";
    private static final String REFUND_DONE = "/logistics/internal/waybills/refund-done";
    private static final String COLLECT_TIMEOUT = "/logistics/internal/waybills/collect-timeout";

    private final WaybillService waybillService;
    private final WaybillCancelService waybillCancelService;
    private final PaymentClient paymentClient;

    @PostMapping(PAID)
    public void markPaid(@Valid @RequestBody WaybillPaidReqVO req) {
        waybillService.markPaid(req.waybillId());
    }

    /**
     * 支付超时收口：先关闭支付单（写 event_type=4），再执行系统取消。
     * 已支付运单不取消；重复调用由支付侧条件关闭与物流侧状态校验共同保证幂等。
     */
    @PostMapping(PAYMENT_TIMEOUT)
    public void paymentTimeout(@Valid @RequestBody WaybillPaymentTimeoutReqVO req) {
        PaymentClient.TimeoutCloseResult result = paymentClient.closeTimeoutPayment(req.waybillId());
        if (result.paid()) {
            return;
        }
        waybillCancelService.timeoutCancel(req.waybillId());
    }

    /** 退款完成回写：支付侧退款终态后推进运单状态。 */
    @PostMapping(REFUND_DONE)
    public void refundDone(@Valid @RequestBody WaybillRefundDoneReqVO req) {
        waybillService.markRefunded(req.waybillId());
    }

    /** 揽收超时回写：揽收截止仍未揽收的运单转异常/取消。 */
    @PostMapping(COLLECT_TIMEOUT)
    public void collectTimeout(@Valid @RequestBody WaybillCollectTimeoutReqVO req) {
        waybillService.markCollectTimeout(req.waybillId());
    }
}
