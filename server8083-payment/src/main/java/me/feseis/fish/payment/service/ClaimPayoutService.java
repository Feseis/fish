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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 理赔赔付：模拟渠道即时打款，按理赔单号幂等。
 * 首次并发赔付撞唯一键后回查已落库记录，保证调用方拿到同一赔付单。
 */
@Service
@RequiredArgsConstructor
public class ClaimPayoutService {

    private static final int STATUS_PAID = 2;
    private static final int CHANNEL_MOCK = 1;

    private final PaymentPayoutMapper payoutMapper;
    private final PaymentNoGenerator noGenerator;
    private final TransactionTemplate transactionTemplate;

    public ClaimPayoutRespDTO payout(ClaimPayoutReqDTO req) {
        if (req == null || req.claimId() == null || req.claimId().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "理赔单不能为空");
        }
        if (req.amount() == null || req.amount().signum() <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "赔付金额必须大于 0");
        }

        LocalDateTime now = LocalDateTime.now();
        Optional<PaymentPayoutRow> existing = payoutMapper.findByClaimId(req.claimId());
        if (existing.isPresent()) {
            return settleExisting(existing.get(), req, now);
        }

        PaymentPayoutRow row = new PaymentPayoutRow();
        row.setPayoutId(UUID.randomUUID().toString());
        row.setClaimId(req.claimId());
        row.setClaimNo(req.claimNo());
        row.setWaybillId(req.waybillId());
        row.setAmount(req.amount());
        row.setPayChannel(CHANNEL_MOCK);
        row.setStatus(STATUS_PAID);
        row.setPaidAt(now);
        try {
            insertPayout(row);
        } catch (DuplicateKeyException e) {
            // 区分 uk_claim 与 uk_payout_no：按理赔单能查到说明并发赔付，直接复用。
            Optional<PaymentPayoutRow> concurrent = payoutMapper.findByClaimId(req.claimId());
            if (concurrent.isPresent()) {
                return settleExisting(concurrent.get(), req, now);
            }
            // 单号冲突：重新生成 payoutNo 重试一次
            try {
                insertPayout(row);
            } catch (DuplicateKeyException retryError) {
                Optional<PaymentPayoutRow> again = payoutMapper.findByClaimId(req.claimId());
                if (again.isPresent()) {
                    return settleExisting(again.get(), req, now);
                }
                throw BizException.of(ErrorCode.INTERNAL, "赔付单落库失败，请稍后重试");
            }
        }
        return toResp(payoutMapper.findByClaimId(req.claimId()).orElseThrow());
    }

    private void insertPayout(PaymentPayoutRow row) {
        transactionTemplate.execute(tx -> {
            row.setPayoutNo(noGenerator.nextPayoutNo());
            row.setChannelTradeNo("MOCK-CP-" + row.getPayoutNo());
            payoutMapper.insert(row);
            return null;
        });
    }

    private ClaimPayoutRespDTO settleExisting(PaymentPayoutRow row, ClaimPayoutReqDTO req,
                                              LocalDateTime now) {
        assertSameAmount(row, req);
        if (!Integer.valueOf(STATUS_PAID).equals(row.getStatus())) {
            payoutMapper.markPaid(row.getPayoutId(), "MOCK-CP-" + row.getPayoutNo(), now);
        }
        return toResp(payoutMapper.findByClaimId(req.claimId()).orElseThrow());
    }

    private static void assertSameAmount(PaymentPayoutRow row, ClaimPayoutReqDTO req) {
        if (row.getAmount() != null && row.getAmount().compareTo(req.amount()) != 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "赔付金额与已存在记录不一致");
        }
    }

    private static ClaimPayoutRespDTO toResp(PaymentPayoutRow row) {
        return new ClaimPayoutRespDTO(row.getPayoutId(), row.getPayoutNo(), row.getStatus(),
                row.getPaidAt(), row.getFailReason());
    }
}
