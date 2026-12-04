package me.feseis.fish.auth.service;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.AccountMapper;
import me.feseis.fish.auth.mapper.model.AccountRow;
import me.feseis.fish.auth.support.AccountStatus;
import me.feseis.fish.auth.vo.password.ResetPasswordReqVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 验证码重置密码。先做账号存在、状态与密码行的只读校验，最后才核销验证码并更新密码，
 * 避免因账号不可用白白消耗验证码。pwd_version 加一使旧会话失效。
 */
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final SmsCodeService smsCodeService;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void reset(ResetPasswordReqVO req) {
        AccountRow account = this.accountMapper.findByPhone(req.phone())
                .orElseThrow(() -> AuthException.of(ErrorCode.NO_ACCOUNT));
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw AuthException.of(ErrorCode.FROZEN);
        }
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw AuthException.of(ErrorCode.CLOSED);
        }
        if (account.getStatus() != AccountStatus.NORMAL) {
            throw AuthException.of(ErrorCode.FROZEN);
        }
        if (this.accountMapper.findPassword(account.getAccountId()).isEmpty()) {
            throw AuthException.of(ErrorCode.INTERNAL, "账号缺少密码记录");
        }

        this.smsCodeService.verify(req.phone(), req.code());

        int affected = this.accountMapper.updatePassword(account.getAccountId(),
                this.passwordEncoder.encode(req.newPassword()));
        if (affected == 0) {
            throw AuthException.of(ErrorCode.INTERNAL, "账号缺少密码记录");
        }
    }
}
