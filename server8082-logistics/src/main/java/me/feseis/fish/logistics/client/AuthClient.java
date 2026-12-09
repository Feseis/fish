package me.feseis.fish.logistics.client;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.auth.api.AuthApiPaths;
import me.feseis.fish.auth.api.dto.AccountAdminPageRespDTO;
import me.feseis.fish.auth.api.dto.AccountLookupRespDTO;
import me.feseis.fish.auth.api.dto.AuditDecisionRespDTO;
import me.feseis.fish.auth.api.dto.RoleGrantReqDTO;
import me.feseis.fish.auth.api.dto.VerifyRespDTO;
import me.feseis.fish.auth.api.dto.WaybillCancelAuditReqDTO;
import me.feseis.fish.contract.AuthHeaders;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.support.LogMask;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * 调 auth 的内部接口换取调用者身份、发起审核。
 * 不在本地解析令牌，避免与 auth 的签发规则重复实现。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthClient {

    private final RestClient authRestClient;

    public VerifyRespDTO verify(String accessToken) {
        VerifyRespDTO response;
        try {
            response = authRestClient.post()
                    .uri(AuthApiPaths.VERIFY_INTERNAL)
                    .header(AuthHeaders.AUTHORIZATION, AuthHeaders.BEARER_PREFIX + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.UNAUTHORIZED);
                            })
                    .body(VerifyRespDTO.class);
        } catch (RestClientException e) {
            log.warn("auth 校验调用失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }

        if (response == null || response.accountId() == null || response.accountId().isBlank()) {
            throw BizException.of(ErrorCode.UNAUTHORIZED);
        }
        return response;
    }

    /**
     * 调 auth 的占位审核接口。当前 auth 侧固定返回通过，此处仍做防御：非 2xx 或 approved=false 一律视为不可用。
     */
    public void auditWaybillCancel(String waybillCancelId,
                                   String waybillId,
                                   Integer cancelReasonId,
                                   Integer statusBefore,
                                   Integer applyOperatorType,
                                   String applyOperatorId) {
        AuditDecisionRespDTO decision;
        try {
            decision = authRestClient.post()
                    .uri(AuthApiPaths.AUDIT_WAYBILL_CANCEL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new WaybillCancelAuditReqDTO(waybillCancelId, waybillId, cancelReasonId,
                            statusBefore, applyOperatorType, applyOperatorId))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUDIT_UNAVAILABLE);
                            })
                    .body(AuditDecisionRespDTO.class);
        } catch (RestClientException e) {
            log.warn("审核占位接口调用失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AUDIT_UNAVAILABLE);
        }
        if (decision == null || !decision.approved()) {
            throw BizException.of(ErrorCode.AUDIT_UNAVAILABLE);
        }
    }

    /** 工作台账号总览：只读分页，账号状态与姓名以 auth 为准。 */
    public AccountAdminPageRespDTO listAccounts(int page, int size) {
        try {
            AccountAdminPageRespDTO response = authRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(AuthApiPaths.ACCOUNTS_INTERNAL)
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.INVALID_PARAM);
                            })
                    .onStatus(HttpStatusCode::is5xxServerError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
                            })
                    .body(AccountAdminPageRespDTO.class);
            if (response == null) {
                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
            }
            return response;
        } catch (RestClientException e) {
            log.warn("auth 账号列表查询失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }
    }

    /** 按手机号取账号与权威姓名。账号不存在映射 404，其余异常视为 auth 不可用。 */
    public AccountLookupRespDTO findAccountByPhone(String phone) {
        try {
            AccountLookupRespDTO response = authRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(AuthApiPaths.ACCOUNT_BY_PHONE)
                            .queryParam("phone", phone)
                            .build())
                    .retrieve()
                    .onStatus(status -> status.value() == 404,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.ACCOUNT_NOT_FOUND);
                            })
                    .onStatus(HttpStatusCode::isError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
                            })
                    .body(AccountLookupRespDTO.class);
            if (response == null || response.accountId() == null) {
                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
            }
            return response;
        } catch (RestClientException e) {
            log.warn("auth 账号查询失败 phone={}: {}", LogMask.maskPhone(phone), e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }
    }

    /** 授予角色。幂等，已授予仍返回 2xx。 */
    public void grantRole(String accountId, int roleId) {
        try {
            authRestClient.post()
                    .uri(AuthApiPaths.GRANT_ROLE_INTERNAL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new RoleGrantReqDTO(accountId, roleId))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
                            })
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("auth 授予角色失败 accountId={} roleId={}: {}", accountId, roleId, e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }
    }

    /** 工作台登录：转调 auth 密码登录，并取出 refresh 令牌原值。 */
    public LoginResult login(String phone, String password) {
        try {
            ResponseEntity<AuthLoginResp> entity = authRestClient.post()
                    .uri("/auth/login/password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new AuthLoginReq(phone, password))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.UNAUTHORIZED, "手机号或密码错误");
                            })
                    .onStatus(HttpStatusCode::is5xxServerError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
                            })
                    .toEntity(AuthLoginResp.class);
            AuthLoginResp body = entity.getBody();
            if (body == null || body.accessToken() == null || body.accessToken().isBlank()) {
                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
            }
            return new LoginResult(body.accessToken(), body.accessExpiresAt(),
                    extractRefreshToken(entity.getHeaders()));
        } catch (RestClientException e) {
            log.warn("auth 登录调用失败 phone={}: {}", LogMask.maskPhone(phone), e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }
    }

    /** 工作台续期：用 refresh 令牌换新 access；auth 顺延时可能重发 refresh。 */
    public RefreshResult refresh(String refreshToken, String accessToken) {
        try {
            RestClient.RequestBodySpec spec = authRestClient.post()
                    .uri("/auth/refresh")
                    .header(HttpHeaders.COOKIE, "refresh_token=" + refreshToken);
            if (accessToken != null && !accessToken.isBlank()) {
                spec = spec.header(AuthHeaders.AUTHORIZATION, AuthHeaders.BEARER_PREFIX + accessToken);
            }
            ResponseEntity<AuthRefreshResp> entity = spec.retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.UNAUTHORIZED);
                            })
                    .onStatus(HttpStatusCode::is5xxServerError,
                            (request, resp) -> {
                                throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
                            })
                    .toEntity(AuthRefreshResp.class);
            AuthRefreshResp body = entity.getBody();
            if (body == null || body.accessToken() == null || body.accessToken().isBlank()) {
                throw BizException.of(ErrorCode.UNAUTHORIZED);
            }
            return new RefreshResult(body.accessToken(), body.accessExpiresAt(),
                    extractRefreshToken(entity.getHeaders()));
        } catch (RestClientException e) {
            log.warn("auth 续期调用失败: {}", e.getMessage());
            throw BizException.of(ErrorCode.AUTH_UNAVAILABLE);
        }
    }

    /** 通知 auth 注销会话；失败不阻断工作台退出。 */
    public void logout(String refreshToken, String accessToken) {
        try {
            RestClient.RequestBodySpec spec = authRestClient.post()
                    .uri("/auth/logout")
                    .header(HttpHeaders.COOKIE,
                            "refresh_token=" + (refreshToken == null ? "" : refreshToken));
            if (accessToken != null && !accessToken.isBlank()) {
                spec = spec.header(AuthHeaders.AUTHORIZATION, AuthHeaders.BEARER_PREFIX + accessToken);
            }
            spec.retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("auth 注销调用失败: {}", e.getMessage());
        }
    }

    private static String extractRefreshToken(HttpHeaders headers) {
        var cookies = headers.get(HttpHeaders.SET_COOKIE);
        if (cookies == null) {
            return null;
        }
        for (String cookie : cookies) {
            if (cookie.startsWith("refresh_token=")) {
                int end = cookie.indexOf(';');
                String value = end < 0
                        ? cookie.substring("refresh_token=".length())
                        : cookie.substring("refresh_token=".length(), end);
                return value.isBlank() ? null : value;
            }
        }
        return null;
    }

    public record LoginResult(String accessToken, OffsetDateTime accessExpiresAt, String refreshToken) {
    }

    public record RefreshResult(String accessToken, OffsetDateTime accessExpiresAt, String refreshToken) {
    }

    public record AuthLoginReq(String phone, String password) {
    }

    public record AuthLoginResp(String accountId, String phone, java.util.List<Integer> roles,
                                String accessToken, OffsetDateTime accessExpiresAt) {
    }

    public record AuthRefreshResp(String accessToken, OffsetDateTime accessExpiresAt) {
    }
}
