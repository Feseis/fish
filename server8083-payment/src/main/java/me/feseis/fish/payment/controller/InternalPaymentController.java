package me.feseis.fish.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.api.PaymentApiPaths;
import me.feseis.fish.payment.api.dto.BizTerminatedReqDTO;
import me.feseis.fish.payment.api.dto.BizTerminatedRespDTO;
import me.feseis.fish.payment.api.dto.ClaimPayoutReqDTO;
import me.feseis.fish.payment.api.dto.ClaimPayoutRespDTO;
import me.feseis.fish.payment.api.dto.PaymentCreateReqDTO;
import me.feseis.fish.payment.api.dto.PaymentCreateRespDTO;
import me.feseis.fish.payment.service.ClaimPayoutService;
import me.feseis.fish.payment.service.PaymentOutboxDispatchService;
import me.feseis.fish.payment.service.PaymentService;
import me.feseis.fish.payment.service.PaymentSettlementService;
import me.feseis.fish.payment.vo.PaymentRespVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付内部接口。只给其他服务调用，与对外接口分路径、分 DTO。
 */
@RestController
@RequiredArgsConstructor
public class InternalPaymentController {

    private final PaymentService paymentService;
    private final PaymentSettlementService paymentSettlementService;
    private final ClaimPayoutService claimPayoutService;
    private final PaymentOutboxDispatchService outboxDispatchService;

    @PostMapping(PaymentApiPaths.CREATE_INTERNAL)
    public ResponseEntity<PaymentCreateRespDTO> create(@Valid @RequestBody PaymentCreateReqDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toCreateResp(paymentService.create(req)));
    }

    @PostMapping(PaymentApiPaths.BIZ_TERMINATED)
    public BizTerminatedRespDTO bizTerminated(@Valid @RequestBody BizTerminatedReqDTO req) {
        return paymentSettlementService.settle(req);
    }

    /** 内部接口：支付超时补偿先行关单，关闭待支付单并补写 event_type=4，重复调用幂等。 */
    @PostMapping("/payment/internal/waybills/{waybillId}/timeout-close")
    public PaymentService.TimeoutCloseResult timeoutClose(
            @org.springframework.web.bind.annotation.PathVariable String waybillId) {
        return paymentService.timeoutCloseByWaybill(waybillId);
    }

    /** 内部接口：手动投递 payment_outbox 到物流，limit 默认 50。 */
    @PostMapping(PaymentApiPaths.CLAIM_PAYOUT)
    public ClaimPayoutRespDTO claimPayout(@Valid @RequestBody ClaimPayoutReqDTO req) {
        return claimPayoutService.payout(req);
    }

    @PostMapping("/payment/internal/outbox/dispatch")
    public void dispatchOutbox() {
        outboxDispatchService.dispatch(50);
    }

    /** 内部接口：已放弃事件人工重投。 */
    @PostMapping("/payment/internal/outbox/{paymentOutboxId}/retry")
    public void retryOutbox(@org.springframework.web.bind.annotation.PathVariable Long paymentOutboxId) {
        outboxDispatchService.retryAbandoned(paymentOutboxId);
    }

    private static PaymentCreateRespDTO toCreateResp(PaymentRespVO vo) {
        return new PaymentCreateRespDTO(
                vo.paymentId(),
                vo.paymentNo(),
                vo.bizType(),
                vo.bizId(),
                vo.amount(),
                vo.payChannel(),
                vo.status(),
                vo.payToken(),
                vo.qrCode(),
                vo.payRemark(),
                vo.expireAt(),
                vo.paidAt(),
                vo.closedAt(),
                vo.createdAt());
    }
}
