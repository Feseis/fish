package me.feseis.fish.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.service.ProfileService;
import me.feseis.fish.auth.service.SessionService;
import me.feseis.fish.auth.vo.profile.ProfileRespVO;
import me.feseis.fish.auth.vo.profile.ProfileUpdateReqVO;
import me.feseis.fish.contract.AuthHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 当前账号资料。账号由 access token 换取，不接受客户端传 accountId。
 */
@RestController
@RequestMapping("/auth/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final SessionService sessionService;
    private final ProfileService profileService;

    @GetMapping
    public ProfileRespVO get(
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false)
            String authorization) {
        return profileService.get(accountId(authorization));
    }

    @PutMapping
    public ProfileRespVO update(
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false)
            String authorization,
            @Valid @RequestBody ProfileUpdateReqVO req) {
        return profileService.update(accountId(authorization), req);
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfileRespVO uploadAvatar(
            @RequestHeader(value = AuthHeaders.AUTHORIZATION, required = false)
            String authorization,
            @RequestPart("file") MultipartFile file) {
        return profileService.uploadAvatar(accountId(authorization), file);
    }

    private String accountId(String authorization) {
        if (authorization == null || !authorization.startsWith(AuthHeaders.BEARER_PREFIX)) {
            throw AuthException.of(ErrorCode.TOKEN_EXPIRED);
        }
        return sessionService.verify(
                authorization.substring(AuthHeaders.BEARER_PREFIX.length())).accountId();
    }
}
