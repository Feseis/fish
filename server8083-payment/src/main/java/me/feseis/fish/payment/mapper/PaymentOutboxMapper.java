package me.feseis.fish.payment.mapper;

import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.payment.mapper.model.PaymentOutboxRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 支付服务事件投递表。支付成功后写事件，由 PaymentOutboxDispatchService 投递给物流。
 * 多实例投递通过 locked_by/locked_until 租约按行认领，不再使用数据库命名锁。
 */
public interface PaymentOutboxMapper {

    /** 同一业务事件重复写入时静默忽略，不阻断业务事务。 */
    @Insert("INSERT INTO payment_outbox (event_id, target_service, event_type, biz_type, biz_id, payment_id, refund_id) "
            + "VALUES (#{eventId}, #{targetService}, #{eventType}, #{bizType}, #{bizId}, #{paymentId}, #{refundId}) "
            + "ON DUPLICATE KEY UPDATE event_id = event_id")
    void insert(@Param("eventId") String eventId,
                @Param("targetService") Integer targetService,
                @Param("eventType") Integer eventType,
                @Param("bizType") Integer bizType,
                @Param("bizId") String bizId,
                @Param("paymentId") String paymentId,
                @Param("refundId") String refundId);

    /**
     * 认领已到重试时间的待投递事件。租约为空或已过期才可认领，认领后其他实例不可见。
     * 租约到期与重试时间统一用数据库 NOW()，避免多实例时钟不一致影响认领。
     * 返回本次认领行数。
     */
    @Update("UPDATE payment_outbox SET locked_by = #{lockedBy}, "
            + "locked_until = DATE_ADD(NOW(), INTERVAL #{leaseSeconds} SECOND) "
            + "WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND event_type IN (1, 2, 3, 4) "
            + "AND (locked_by IS NULL OR locked_until IS NULL OR locked_until < NOW()) "
            + "AND (next_retry_at IS NULL OR next_retry_at <= NOW()) "
            + "ORDER BY payment_outbox_id LIMIT #{limit}")
    int claimDue(@Param("targetService") Integer targetService,
                 @Param("lockedBy") String lockedBy,
                 @Param("leaseSeconds") int leaseSeconds,
                 @Param("limit") int limit);

    /** 手动补投：忽略 next_retry_at，立即认领可投递事件。 */
    @Update("UPDATE payment_outbox SET locked_by = #{lockedBy}, "
            + "locked_until = DATE_ADD(NOW(), INTERVAL #{leaseSeconds} SECOND) "
            + "WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND event_type IN (1, 2, 3, 4) "
            + "AND (locked_by IS NULL OR locked_until IS NULL OR locked_until < NOW()) "
            + "ORDER BY payment_outbox_id LIMIT #{limit}")
    int claimPending(@Param("targetService") Integer targetService,
                     @Param("lockedBy") String lockedBy,
                     @Param("leaseSeconds") int leaseSeconds,
                     @Param("limit") int limit);

    /** 读取本实例本次租约认领到的事件。 */
    @Select("SELECT * FROM payment_outbox WHERE locked_by = #{lockedBy} AND status IN (1, 3) "
            + "ORDER BY payment_outbox_id")
    List<PaymentOutboxRow> findClaimed(@Param("lockedBy") String lockedBy);

    @Update("UPDATE payment_outbox SET status = 2, last_error = NULL, next_retry_at = NULL, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE payment_outbox_id = #{paymentOutboxId} AND status IN (1, 3) "
            + "AND locked_by = #{lockedBy}")
    int markDelivered(@Param("paymentOutboxId") Long paymentOutboxId,
                      @Param("lockedBy") String lockedBy);

    @Update("UPDATE payment_outbox SET status = 3, retry_count = #{retryCount}, "
            + "next_retry_at = #{nextRetryAt}, last_error = #{lastError}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE payment_outbox_id = #{paymentOutboxId} AND status IN (1, 3) "
            + "AND locked_by = #{lockedBy}")
    int markRetry(@Param("paymentOutboxId") Long paymentOutboxId,
                  @Param("lockedBy") String lockedBy,
                  @Param("retryCount") int retryCount,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("lastError") String lastError);

    @Update("UPDATE payment_outbox SET status = 4, retry_count = retry_count + 1, "
            + "last_error = #{lastError}, locked_by = NULL, locked_until = NULL "
            + "WHERE payment_outbox_id = #{paymentOutboxId} AND status IN (1, 3) "
            + "AND locked_by = #{lockedBy}")
    int markAbandoned(@Param("paymentOutboxId") Long paymentOutboxId,
                      @Param("lockedBy") String lockedBy,
                      @Param("lastError") String lastError);

    /** 已放弃事件人工重投：回到待投递并清零重试。 */
    @Update("UPDATE payment_outbox SET status = 1, retry_count = 0, next_retry_at = NULL, "
            + "last_error = NULL, locked_by = NULL, locked_until = NULL "
            + "WHERE payment_outbox_id = #{paymentOutboxId} AND status = 4")
    int resetAbandoned(@Param("paymentOutboxId") Long paymentOutboxId);
}
