package me.feseis.fish.auth.mapper;

import java.time.LocalDateTime;
import java.util.Optional;

import me.feseis.fish.auth.mapper.model.SessionRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface SessionMapper {

    @Insert("""
            INSERT INTO auth_session
              (auth_session_id, auth_account_id, refresh_hash, pwd_version, status, login_at, last_active_at, expire_at)
            VALUES
              (#{sessionId}, #{accountId}, #{refreshHash}, #{pwdVersion}, 1, #{loginAt}, #{loginAt}, #{expireAt})
            """)
    void insert(@Param("sessionId") String sessionId,
                @Param("accountId") String accountId,
                @Param("refreshHash") String refreshHash,
                @Param("pwdVersion") int pwdVersion,
                @Param("loginAt") LocalDateTime loginAt,
                @Param("expireAt") LocalDateTime expireAt);

    @Select("""
            SELECT auth_session_id AS session_id, auth_account_id AS account_id,
                   pwd_version, status, expire_at
            FROM auth_session
            WHERE refresh_hash = #{refreshHash}
            """)
    Optional<SessionRow> findByRefreshHash(@Param("refreshHash") String refreshHash);

    @Select("""
            SELECT auth_session_id AS session_id, auth_account_id AS account_id,
                   pwd_version, status, expire_at
            FROM auth_session
            WHERE auth_session_id = #{sessionId}
            """)
    Optional<SessionRow> findBySessionId(@Param("sessionId") String sessionId);

    @Update("UPDATE auth_session SET last_active_at = #{now} WHERE auth_session_id = #{sessionId}")
    void touch(@Param("sessionId") String sessionId, @Param("now") LocalDateTime now);

    /** 自动续期：只顺延 refresh 过期时间，不轮换 refresh 令牌。 */
    @Update("""
            UPDATE auth_session
            SET expire_at = #{expireAt}, last_active_at = #{now}
            WHERE auth_session_id = #{sessionId} AND status = 1
            """)
    int extend(@Param("sessionId") String sessionId,
               @Param("expireAt") LocalDateTime expireAt,
               @Param("now") LocalDateTime now);

    /** 结束会话：status 2 登出 / 3 被踢 / 4 过期，同时记 logout_at。 */
    @Update("""
            UPDATE auth_session
            SET status = #{status}, logout_at = #{now}
            WHERE auth_session_id = #{sessionId}
            """)
    void close(@Param("sessionId") String sessionId,
               @Param("status") int status,
               @Param("now") LocalDateTime now);

    /** 定时任务：把已过期的活跃会话批量落为过期状态。 */
    @Update("""
            UPDATE auth_session
            SET status = #{status}, logout_at = #{now}
            WHERE status = 1 AND expire_at < #{now}
            """)
    int closeExpired(@Param("status") int status, @Param("now") LocalDateTime now);
}
