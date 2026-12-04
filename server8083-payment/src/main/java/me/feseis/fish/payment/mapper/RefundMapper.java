package me.feseis.fish.payment.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.payment.mapper.model.RefundRow;
import me.feseis.fish.payment.mapper.model.RefundTaskRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface RefundMapper {

    @Insert("INSERT INTO refund (refund_id, refund_no, payment_id, amount, refund_source, reason, status) "
            + "VALUES (#{refundId}, #{refundNo}, #{paymentId}, #{amount}, #{refundSource}, #{reason}, #{status})")
    void insert(RefundRow row);

    @Select("SELECT * FROM refund WHERE payment_id = #{paymentId}")
    Optional<RefundRow> findByPaymentId(@Param("paymentId") String paymentId);

    @Select("SELECT * FROM refund WHERE refund_id = #{refundId}")
    Optional<RefundRow> findById(@Param("refundId") String refundId);

    /** 退款成功。条件更新保证重复回调只生效一次。 */
    @Update("UPDATE refund SET status = 2, channel_refund_no = #{channelRefundNo}, "
            + "refunded_at = #{refundedAt}, refund_remark = NULL "
            + "WHERE refund_id = #{refundId} AND status = 1")
    int markRefunded(@Param("refundId") String refundId,
                     @Param("channelRefundNo") String channelRefundNo,
                     @Param("refundedAt") LocalDateTime refundedAt);

    /** 退款回查成功（租约内）：仅租约持有者可回写，成功即释放租约。 */
    @Update("UPDATE refund SET status = 2, channel_refund_no = #{channelRefundNo}, "
            + "refunded_at = #{refundedAt}, refund_remark = NULL, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE refund_id = #{refundId} AND status = 1 AND locked_by = #{lockedBy}")
    int markRefundedByLease(@Param("refundId") String refundId,
                            @Param("lockedBy") String lockedBy,
                            @Param("channelRefundNo") String channelRefundNo,
                            @Param("refundedAt") LocalDateTime refundedAt);

    /** 退款回查：支付宝渠道仍未完成且租约空闲的退款单。 */
    @Select("SELECT r.refund_id, r.payment_id, r.refund_no, r.amount, r.retry_count, "
            + "p.payment_no, p.biz_type, p.biz_id "
            + "FROM refund r JOIN payment p ON p.payment_id = r.payment_id "
            + "WHERE r.status = 1 AND p.pay_channel = 2 "
            + "AND (r.locked_by IS NULL OR r.locked_until IS NULL OR r.locked_until < NOW()) "
            + "ORDER BY r.refund_id LIMIT #{limit}")
    List<RefundTaskRow> listPendingAlipay(@Param("limit") int limit);

    /** 租约认领：只认领待退款且租约空闲的行，租约到期时间用数据库 NOW() 计算。 */
    @Update("UPDATE refund SET locked_by = #{lockedBy}, "
            + "locked_until = DATE_ADD(NOW(), INTERVAL #{leaseSeconds} SECOND) "
            + "WHERE refund_id = #{refundId} AND status = 1 "
            + "AND (locked_by IS NULL OR locked_until IS NULL OR locked_until < NOW())")
    int claim(@Param("refundId") String refundId,
              @Param("lockedBy") String lockedBy,
              @Param("leaseSeconds") int leaseSeconds);

    /** 释放租约：仅持有者可释放。 */
    @Update("UPDATE refund SET locked_by = NULL, locked_until = NULL "
            + "WHERE refund_id = #{refundId} AND locked_by = #{lockedBy}")
    int release(@Param("refundId") String refundId,
                @Param("lockedBy") String lockedBy);

    /**
     * 退款重试失败：次数 +1；达到上限置 status=3 失败终态并写备注，同时释放租约。
     * status 赋值在前，确保 CASE 读到的是自增前的 retry_count。
     */
    @Update("UPDATE refund SET "
            + "status = CASE WHEN retry_count + 1 >= #{maxRetry} THEN 3 ELSE status END, "
            + "retry_count = retry_count + 1, refund_remark = #{failReason}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE refund_id = #{refundId} AND status = 1 AND locked_by = #{lockedBy}")
    int markRetryFailed(@Param("refundId") String refundId,
                        @Param("lockedBy") String lockedBy,
                        @Param("maxRetry") int maxRetry,
                        @Param("failReason") String failReason);
}
