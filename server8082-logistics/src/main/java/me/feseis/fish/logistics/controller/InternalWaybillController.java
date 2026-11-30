package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.WaybillCancelService;
import me.feseis.fish.logistics.service.WaybillService;
import me.feseis.fish.logistics.vo.waybill.WaybillPaidReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPaymentTimeoutReqVO;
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

    private final WaybillService waybillService;
    private final WaybillCancelService waybillCancelService;

    @PostMapping(PAID)
    public void markPaid(@Valid @RequestBody WaybillPaidReqVO req) {
        waybillService.markPaid(req.waybillId());
    }

    @PostMapping(PAYMENT_TIMEOUT)
    public void paymentTimeout(@Valid @RequestBody WaybillPaymentTimeoutReqVO req) {
        waybillCancelService.timeoutCancel(req.waybillId());
    }
}
