package me.feseis.fish.payment.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.payment.api.dto.ClaimPayoutReqDTO;
import me.feseis.fish.payment.api.dto.ClaimPayoutRespDTO;
import me.feseis.fish.payment.exp.BizException;
import me.feseis.fish.payment.exp.ErrorCode;
import me.feseis.fish.payment.mapper.PaymentPayoutMapper;
import me.feseis.fish.payment.mapper.model.PaymentPayoutRow;
import me.feseis.fish.payment.support.PaymentNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 理赔赔付：模拟渠道即时打款，按理赔单号幂等。
 */
@Service
@RequiredArgsConstructor
public class ClaimPayoutService {

    private static final int STATUS_PAID = 2;
    private static final int CHANNEL_MOCK = 1;

    private final PaymentPayoutMapper payoutMapper;
    private final PaymentNoGenerator noGenerator;

    @Transactional
    public ClaimPayoutRespDTO payout(ClaimPayoutReqDTO req) {
        if (req == null || req.claimId() == null || req.claimId().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "理赔单不能为空");
        }
        if (req.amount() == null || req.amount().signum() <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "赔付金额必须大于 0");
        }

        LocalDateTime now = LocalDateTime.now();
        Optional<PaymentPayoutRow> existing = payoutMapper.findByClaimId(req.claimId());
        if (existing.isPresent() && Integer.valueOf(STATUS_PAID).equals(existing.get().getStatus())) {
            return toResp(existing.get());
        }
        if (existing.isPresent()) {
            PaymentPayoutRow row = existing.get();
            payoutMapper.markPaid(row.getPayoutId(), "MOCK-CP-" + row.getPayoutNo(), now);
            return toResp(payoutMapper.findByClaimId(req.claimId()).orElseThrow());
        }

        PaymentPayoutRow row = new PaymentPayoutRow();
        row.setPayoutId(UUID.randomUUID().toString());
        row.setPayoutNo(noGenerator.nextPayoutNo());
        row.setClaimId(req.claimId());
        row.setClaimNo(req.claimNo());
        row.setWaybillId(req.waybillId());
        row.setAmount(req.amount());
        row.setPayChannel(CHANNEL_MOCK);
        row.setStatus(STATUS_PAID);
        row.setChannelTradeNo("MOCK-CP-" + row.getPayoutNo());
        row.setPaidAt(now);
        payoutMapper.insert(row);
        return toResp(payoutMapper.findByClaimId(req.claimId()).orElseThrow());
    }

    private static ClaimPayoutRespDTO toResp(PaymentPayoutRow row) {
        return new ClaimPayoutRespDTO(row.getPayoutId(), row.getPayoutNo(), row.getStatus(),
                row.getPaidAt(), row.getFailReason());
    }
}
