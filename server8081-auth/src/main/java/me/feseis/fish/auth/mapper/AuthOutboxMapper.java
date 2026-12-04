package me.feseis.fish.auth.mapper;

import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.auth.mapper.model.AuthOutboxRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface AuthOutboxMapper {

    /** 业务事务内写事件，主键自增；不做幂等合并，调用方保证只在值变化时写入。 */
    @Insert("INSERT INTO auth_outbox (target_service, event_type, auth_account_id, old_value, new_value) "
            + "VALUES (#{targetService}, #{eventType}, #{authAccountId}, "
            + "#{oldValue,jdbcType=VARCHAR}, #{newValue,jdbcType=VARCHAR})")
    void insert(@Param("targetService") Integer targetService,
                @Param("eventType") Integer eventType,
                @Param("authAccountId") String authAccountId,
                @Param("oldValue") String oldValue,
                @Param("newValue") String newValue);

    /** 待投递与待重试事件；跳过租约未到期的事件，避免多实例重复投递。 */
    @Select("SELECT * FROM auth_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND (next_retry_at IS NULL OR next_retry_at <= #{now}) "
            + "AND (locked_until IS NULL OR locked_until <= #{now}) "
            + "ORDER BY auth_outbox_id LIMIT #{limit}")
    List<AuthOutboxRow> findDue(@Param("targetService") Integer targetService,
                                @Param("now") LocalDateTime now,
                                @Param("limit") int limit);

    /** 领取投递租约；返回 1 表示领取成功，0 表示已被其他实例领取。 */
    @Update("UPDATE auth_outbox SET locked_by = #{owner}, locked_until = #{lockedUntil} "
            + "WHERE auth_outbox_id = #{authOutboxId} AND status IN (1, 3) "
            + "AND (locked_until IS NULL OR locked_until <= #{now})")
    int claim(@Param("authOutboxId") Long authOutboxId,
              @Param("owner") String owner,
              @Param("now") LocalDateTime now,
              @Param("lockedUntil") LocalDateTime lockedUntil);

    @Update("UPDATE auth_outbox SET status = 2, last_error = NULL, next_retry_at = NULL, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE auth_outbox_id = #{authOutboxId} AND locked_by = #{owner} AND status IN (1, 3)")
    int markDelivered(@Param("authOutboxId") Long authOutboxId,
                      @Param("owner") String owner);

    @Update("UPDATE auth_outbox SET status = 3, retry_count = #{retryCount}, "
            + "next_retry_at = #{nextRetryAt}, last_error = #{lastError}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE auth_outbox_id = #{authOutboxId} AND locked_by = #{owner} "
            + "AND status IN (1, 3) AND retry_count = #{expectedRetryCount}")
    int markRetry(@Param("authOutboxId") Long authOutboxId,
                  @Param("owner") String owner,
                  @Param("expectedRetryCount") Integer expectedRetryCount,
                  @Param("retryCount") Integer retryCount,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("lastError") String lastError);

    @Update("UPDATE auth_outbox SET status = 4, retry_count = retry_count + 1, "
            + "next_retry_at = NULL, last_error = #{lastError}, "
            + "locked_by = NULL, locked_until = NULL "
            + "WHERE auth_outbox_id = #{authOutboxId} AND locked_by = #{owner} AND status IN (1, 3)")
    int markAbandoned(@Param("authOutboxId") Long authOutboxId,
                      @Param("owner") String owner,
                      @Param("lastError") String lastError);
}
