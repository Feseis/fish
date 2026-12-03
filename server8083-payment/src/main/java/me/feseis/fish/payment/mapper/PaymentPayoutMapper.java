package me.feseis.fish.payment.mapper;

import java.time.LocalDateTime;
import java.util.Optional;

import me.feseis.fish.payment.mapper.model.PaymentPayoutRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface PaymentPayoutMapper {

    @Insert("INSERT INTO payment_payout (payout_id, payout_no, claim_id, claim_no, waybill_id, "
            + "payment_id, amount, pay_channel, status, channel_trade_no, paid_at) "
            + "VALUES (#{payoutId}, #{payoutNo}, #{claimId}, #{claimNo}, #{waybillId}, "
            + "#{paymentId}, #{amount}, #{payChannel}, #{status}, #{channelTradeNo}, #{paidAt})")
    void insert(PaymentPayoutRow row);

    @Select("SELECT * FROM payment_payout WHERE claim_id = #{claimId}")
    Optional<PaymentPayoutRow> findByClaimId(@Param("claimId") String claimId);

    @Update("UPDATE payment_payout SET status = 2, channel_trade_no = #{channelTradeNo}, "
            + "paid_at = #{paidAt}, fail_reason = NULL "
            + "WHERE payout_id = #{payoutId} AND status IN (1, 3)")
    int markPaid(@Param("payoutId") String payoutId,
                 @Param("channelTradeNo") String channelTradeNo,
                 @Param("paidAt") LocalDateTime paidAt);
}
