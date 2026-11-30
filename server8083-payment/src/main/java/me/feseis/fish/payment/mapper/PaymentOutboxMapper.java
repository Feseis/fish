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

    /** 投递 1 到付超时报备、2 退款完成、3 支付成功、4 支付超时关闭。 */
    @Select("SELECT * FROM payment_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND event_type IN (1, 2, 3, 4) ORDER BY payment_outbox_id LIMIT #{limit}")
    List<PaymentOutboxRow> findPending(@Param("targetService") Integer targetService,
                                       @Param("limit") int limit);

    /** 定时任务：只捞已到重试时间的待投递事件；手动 dispatch 仍走 findPending。 */
    @Select("SELECT * FROM payment_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND event_type IN (1, 2, 3, 4) "
            + "AND (next_retry_at IS NULL OR next_retry_at <= #{now}) "
            + "ORDER BY payment_outbox_id LIMIT #{limit}")
    List<PaymentOutboxRow> findDue(@Param("targetService") Integer targetService,
                                   @Param("now") LocalDateTime now,
                                   @Param("limit") int limit);

    @Update("UPDATE payment_outbox SET status = 2, last_error = NULL, next_retry_at = NULL "
            + "WHERE payment_outbox_id = #{paymentOutboxId}")
    int markDelivered(@Param("paymentOutboxId") Long paymentOutboxId);

    @Update("UPDATE payment_outbox SET status = 3, retry_count = #{retryCount}, "
            + "next_retry_at = #{nextRetryAt}, last_error = #{lastError} "
            + "WHERE payment_outbox_id = #{paymentOutboxId}")
    int markRetry(@Param("paymentOutboxId") Long paymentOutboxId,
                  @Param("retryCount") int retryCount,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("lastError") String lastError);

    @Update("UPDATE payment_outbox SET status = 4, retry_count = retry_count + 1, "
            + "last_error = #{lastError} WHERE payment_outbox_id = #{paymentOutboxId}")
    int markAbandoned(@Param("paymentOutboxId") Long paymentOutboxId,
                      @Param("lastError") String lastError);

    /** 已放弃事件人工重投：回到待投递并清零重试。 */
    @Update("UPDATE payment_outbox SET status = 1, retry_count = 0, next_retry_at = NULL, "
            + "last_error = NULL WHERE payment_outbox_id = #{paymentOutboxId} AND status = 4")
    int resetAbandoned(@Param("paymentOutboxId") Long paymentOutboxId);

    /** 多实例投递互斥：MySQL 命名锁，0 表示已被其他实例占用。 */
    @Select("SELECT GET_LOCK('payment_outbox_dispatch', 0)")
    Integer acquireDispatchLock();

    @Select("SELECT RELEASE_LOCK('payment_outbox_dispatch')")
    Integer releaseDispatchLock();
}
