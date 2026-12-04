package me.feseis.fish.auth.controller;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.api.AuthApiPaths;
import me.feseis.fish.auth.api.dto.VerifyRespDTO;
import me.feseis.fish.auth.mapper.AccountMapper;
import me.feseis.fish.auth.mapper.model.AccountDetailRow;
import me.feseis.fish.auth.service.SessionService;
import me.feseis.fish.auth.support.BearerTokens;
import me.feseis.fish.auth.vo.verify.VerifyRespVO;
import me.feseis.fish.contract.AuthHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部令牌校验。供其他服务调用，与对外 /auth/verify 分开，响应字段可以各自演进。
 */
@RestController
@RequiredArgsConstructor
public class InternalVerifyController {

    private final SessionService sessionService;
    private final AccountMapper accountMapper;

    @PostMapping(AuthApiPaths.VERIFY_INTERNAL)
    public VerifyRespDTO verify(
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false) String authorization) {
        VerifyRespVO view = sessionService.verify(BearerTokens.resolve(authorization));
        AccountDetailRow detail = accountMapper.findDetailById(view.accountId()).orElse(null);
        return new VerifyRespDTO(
                view.sessionId(),
                view.accountId(),
                view.roles(),
                detail == null ? null : detail.getPhone(),
                detail == null ? null : detail.getRealName(),
                detail == null ? null : detail.getNickname());
    }
}
