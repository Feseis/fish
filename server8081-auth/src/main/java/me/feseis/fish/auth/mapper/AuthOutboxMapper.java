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

    /** 待投递与待重试事件；定时任务按 next_retry_at 过滤。 */
    @Select("SELECT * FROM auth_outbox WHERE status IN (1, 3) AND target_service = #{targetService} "
            + "AND (next_retry_at IS NULL OR next_retry_at <= #{now}) "
            + "ORDER BY auth_outbox_id LIMIT #{limit}")
    List<AuthOutboxRow> findDue(@Param("targetService") Integer targetService,
                                @Param("now") LocalDateTime now,
                                @Param("limit") int limit);

    @Update("UPDATE auth_outbox SET status = 2, last_error = NULL, next_retry_at = NULL "
            + "WHERE auth_outbox_id = #{authOutboxId}")
    int markDelivered(@Param("authOutboxId") Long authOutboxId);

    @Update("UPDATE auth_outbox SET status = 3, retry_count = #{retryCount}, "
            + "next_retry_at = #{nextRetryAt}, last_error = #{lastError} "
            + "WHERE auth_outbox_id = #{authOutboxId}")
    int markRetry(@Param("authOutboxId") Long authOutboxId,
                  @Param("retryCount") Integer retryCount,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("lastError") String lastError);

    @Update("UPDATE auth_outbox SET status = 4, retry_count = retry_count + 1, "
            + "next_retry_at = NULL, last_error = #{lastError} "
            + "WHERE auth_outbox_id = #{authOutboxId}")
    int markAbandoned(@Param("authOutboxId") Long authOutboxId,
                      @Param("lastError") String lastError);
}
