package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.logistics.mapper.model.EventOutboxRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface EventOutboxMapper {

    /** 同一业务事件重复写入时静默忽略，不阻断业务事务。 */
    @Insert("INSERT INTO event_outbox (event_id, target_service, event_type, biz_type, biz_id, waybill_id) "
            + "VALUES (#{eventId}, #{targetService}, #{eventType}, #{bizType}, #{bizId}, #{waybillId}) "
            + "ON DUPLICATE KEY UPDATE event_id = event_id")
    void insert(@Param("eventId") String eventId,
                @Param("targetService") Integer targetService,
                @Param("eventType") Integer eventType,
                @Param("bizType") Integer bizType,
                @Param("bizId") String bizId,
                @Param("waybillId") String waybillId);

    /**
     * 待投递与待重试事件。手动触发时忽略 next_retry_at，允许立即重试；
     * 定时任务走 findDue，按 next_retry_at 过滤。两者都只捞租约空闲的事件。
     */
    @Select("SELECT * FROM event_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND (locked_until IS NULL OR locked_until <= #{now}) "
            + "ORDER BY event_outbox_id LIMIT #{limit}")
    List<EventOutboxRow> findPending(@Param("targetService") Integer targetService,
                                     @Param("now") LocalDateTime now,
                                     @Param("limit") int limit);

    /** 定时任务：只捞已到重试时间的待投递事件；手动 dispatch 仍走 findPending。 */
    @Select("SELECT * FROM event_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND (next_retry_at IS NULL OR next_retry_at <= #{now}) "
            + "AND (locked_until IS NULL OR locked_until <= #{now}) "
            + "ORDER BY event_outbox_id LIMIT #{limit}")
    List<EventOutboxRow> findDue(@Param("targetService") Integer targetService,
                                 @Param("now") LocalDateTime now,
                                 @Param("limit") int limit);

    /**
     * 租约认领：只有租约空闲的事件能被抢到，返回 1 表示认领成功。
     * 状态按 (1,3) 再次校验，避免认领前已被其他实例投递完成。
     */
    @Update("UPDATE event_outbox SET locked_by = #{owner}, locked_until = #{lockedUntil} "
            + "WHERE event_outbox_id = #{eventOutboxId} AND status IN (1, 3) "
            + "AND (locked_until IS NULL OR locked_until <= #{now})")
    int claimLease(@Param("eventOutboxId") Long eventOutboxId,
                   @Param("owner") String owner,
                   @Param("lockedUntil") LocalDateTime lockedUntil,
                   @Param("now") LocalDateTime now);

    /** 按租约查询：读回本次投递认领到的权威状态（含最新 retry_count）。 */
    @Select("SELECT * FROM event_outbox WHERE locked_by = #{owner} AND status IN (1, 3) "
            + "ORDER BY event_outbox_id")
    List<EventOutboxRow> findLeased(@Param("owner") String owner);

    @Update("UPDATE event_outbox SET locked_by = NULL, locked_until = NULL "
            + "WHERE event_outbox_id = #{eventOutboxId} AND locked_by = #{owner}")
    int releaseLease(@Param("eventOutboxId") Long eventOutboxId,
                     @Param("owner") String owner);

    @Update("UPDATE event_outbox SET status = 2, last_error = NULL, next_retry_at = NULL, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE event_outbox_id = #{eventOutboxId} AND status IN (1, 3) "
            + "AND locked_by = #{owner}")
    int markDelivered(@Param("eventOutboxId") Long eventOutboxId,
                      @Param("owner") String owner);

    /** 带 retry_count 期望值，避免同一事件的并发重试互相覆盖计数。 */
    @Update("UPDATE event_outbox SET status = 3, retry_count = #{retryCount}, "
            + "next_retry_at = #{nextRetryAt}, last_error = #{lastError}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE event_outbox_id = #{eventOutboxId} AND status IN (1, 3) "
            + "AND retry_count = #{expectedRetryCount} AND locked_by = #{owner}")
    int markRetry(@Param("eventOutboxId") Long eventOutboxId,
                  @Param("expectedRetryCount") Integer expectedRetryCount,
                  @Param("retryCount") Integer retryCount,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("lastError") String lastError,
                  @Param("owner") String owner);

    @Update("UPDATE event_outbox SET status = 4, retry_count = retry_count + 1, "
            + "next_retry_at = NULL, last_error = #{lastError}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE event_outbox_id = #{eventOutboxId} AND status IN (1, 3) "
            + "AND locked_by = #{owner}")
    int markAbandoned(@Param("eventOutboxId") Long eventOutboxId,
                      @Param("lastError") String lastError,
                      @Param("owner") String owner);

    /** 死信重投：已放弃事件回到待投递，清空重试时间与错误，返回 1 表示确实重置成功。 */
    @Update("UPDATE event_outbox SET status = 1, retry_count = 0, next_retry_at = NULL, "
            + "last_error = NULL, locked_by = NULL, locked_until = NULL "
            + "WHERE event_outbox_id = #{eventOutboxId} AND status = 4")
    int resetAbandoned(@Param("eventOutboxId") Long eventOutboxId);
}
