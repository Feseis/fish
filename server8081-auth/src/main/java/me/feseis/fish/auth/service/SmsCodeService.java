package me.feseis.fish.auth.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.client.SmsClient;
import me.feseis.fish.auth.config.properties.AuthProperties;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * 验证码的生成、频控与校验。
 *
 * <p>key 设计：
 * <ul>
 *   <li>{@code auth:sms:code:{phone}} 验证码，校验成功即删除，防重放</li>
 *   <li>{@code auth:sms:cd:{phone}} 重发冷却，命中即拒绝</li>
 *   <li>{@code auth:sms:try:{phone}} 校验失败次数，TTL 与验证码一致</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class SmsCodeService {

    private static final String CODE_KEY = "auth:sms:code:";
    private static final String CD_KEY = "auth:sms:cd:";
    private static final String TRY_KEY = "auth:sms:try:";
    private static final int MAX_ATTEMPTS = 5;
    private static final long VERIFIED = 1L;
    private static final long EXPIRED = 0L;
    private static final long TOO_MANY = -2L;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 原子校验：命中才删除验证码；未命中累加尝试次数，达到上限删除验证码与计数。
     * 返回 1 成功 / 0 已过期 / -1 错误 / -2 尝试过多。
     */
    private static final DefaultRedisScript<Long> VERIFY_SCRIPT = new DefaultRedisScript<>("""
            local saved = redis.call('GET', KEYS[1])
            if not saved then
              return 0
            end
            if saved ~= ARGV[1] then
              local tries = redis.call('INCR', KEYS[2])
              if tries == 1 then
                redis.call('PEXPIRE', KEYS[2], ARGV[3])
              end
              if tries >= tonumber(ARGV[2]) then
                redis.call('DEL', KEYS[1])
                redis.call('DEL', KEYS[2])
                return -2
              end
              return -1
            end
            redis.call('DEL', KEYS[1])
            redis.call('DEL', KEYS[2])
            return 1
            """, Long.class);

    private final StringRedisTemplate redis;
    private final SmsClient smsClient;
    private final AuthProperties props;

    /** 生成验证码并委托短信服务发送；先校验号码已在短信沙盒登记，冷却期内重复请求直接拒绝。 */
    public void sendCode(String phone) {
        if (!smsClient.phoneExists(phone)) {
            throw AuthException.of(ErrorCode.PHONE_UNREGISTERED);
        }
        Boolean acquired = redis.opsForValue()
                .setIfAbsent(CD_KEY + phone, "1", props.sms().resendInterval());
        if (!Boolean.TRUE.equals(acquired)) {
            throw AuthException.of(ErrorCode.RATE_LIMITED);
        }
        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        redis.delete(TRY_KEY + phone);
        redis.opsForValue().set(CODE_KEY + phone, code, props.sms().codeTtl());
        try {
            smsClient.sendLoginCode(phone, code);
        } catch (RuntimeException e) {
            // 投递失败即回滚：不能让用户对着收不到的码，还被冷却锁住
            redis.delete(CODE_KEY + phone);
            redis.delete(CD_KEY + phone);
            throw e;
        }
    }

    /** 校验验证码：比对成功才删除，失败累加尝试次数，超过上限作废验证码。 */
    public void verify(String phone, String code) {
        Long result = redis.execute(VERIFY_SCRIPT,
                List.of(CODE_KEY + phone, TRY_KEY + phone),
                code,
                String.valueOf(MAX_ATTEMPTS),
                String.valueOf(props.sms().codeTtl().toMillis()));
        long outcome = result == null ? EXPIRED : result;
        if (outcome == VERIFIED) {
            return;
        }
        if (outcome == EXPIRED) {
            throw AuthException.of(ErrorCode.SMS_EXPIRED);
        }
        if (outcome == TOO_MANY) {
            throw AuthException.of(ErrorCode.RATE_LIMITED);
        }
        throw AuthException.of(ErrorCode.SMS_WRONG);
    }
}
