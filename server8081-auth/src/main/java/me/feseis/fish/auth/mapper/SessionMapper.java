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
              (auth_session_id, auth_account_id, refresh_hash, pwd_version, status,
               login_at, last_active_at, expire_at, absolute_expire_at)
            VALUES
              (#{sessionId}, #{accountId}, #{refreshHash}, #{pwdVersion}, 1,
               #{loginAt}, #{loginAt}, #{expireAt}, #{absoluteExpireAt})
            """)
    void insert(@Param("sessionId") String sessionId,
                @Param("accountId") String accountId,
                @Param("refreshHash") String refreshHash,
                @Param("pwdVersion") int pwdVersion,
                @Param("loginAt") LocalDateTime loginAt,
                @Param("expireAt") LocalDateTime expireAt,
                @Param("absoluteExpireAt") LocalDateTime absoluteExpireAt);

    @Select("""
            SELECT auth_session_id AS session_id, auth_account_id AS account_id,
                   refresh_hash, pwd_version, status, expire_at, absolute_expire_at
            FROM auth_session
            WHERE refresh_hash = #{refreshHash}
            """)
    Optional<SessionRow> findByRefreshHash(@Param("refreshHash") String refreshHash);

    @Select("""
            SELECT auth_session_id AS session_id, auth_account_id AS account_id,
                   refresh_hash, pwd_version, status, expire_at, absolute_expire_at
            FROM auth_session
            WHERE auth_session_id = #{sessionId}
            """)
    Optional<SessionRow> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * 续期轮换：仅当旧 refresh 哈希仍与库中一致时替换，防止旧令牌重放或并发续期重复签发。
     * expire_at 已由调用方按绝对上限收敛。
     */
    @Update("""
            UPDATE auth_session
            SET refresh_hash = #{refreshHash}, expire_at = #{expireAt}, last_active_at = #{now}
            WHERE auth_session_id = #{sessionId} AND status = 1 AND refresh_hash = #{oldRefreshHash}
            """)
    int rotate(@Param("sessionId") String sessionId,
               @Param("oldRefreshHash") String oldRefreshHash,
               @Param("refreshHash") String refreshHash,
               @Param("expireAt") LocalDateTime expireAt,
               @Param("now") LocalDateTime now);

    /** 宽限期旧令牌换新：无旧哈希条件，但宽限键已由调用方一次性消费。 */
    @Update("""
            UPDATE auth_session
            SET refresh_hash = #{refreshHash}, expire_at = #{expireAt}, last_active_at = #{now}
            WHERE auth_session_id = #{sessionId} AND status = 1
            """)
    int rotateActive(@Param("sessionId") String sessionId,
                     @Param("refreshHash") String refreshHash,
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
