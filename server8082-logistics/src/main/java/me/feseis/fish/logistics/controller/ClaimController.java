package me.feseis.fish.logistics.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.ClaimService;
import me.feseis.fish.logistics.vo.claim.ClaimCreateReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户理赔：申请、我的理赔、详情与撤销。
 */
@RestController
@RequestMapping("/logistics/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public ResponseEntity<ClaimVO> create(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_NAME, required = false)
                    String accountName,
            @Valid @RequestBody ClaimCreateReqVO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.createByUser(accountId, accountName, req));
    }

    @GetMapping
    public List<ClaimVO> list(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return claimService.listMine(accountId, page, size);
    }

    @GetMapping("/{claimId}")
    public ClaimVO detail(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String claimId) {
        return claimService.getMine(accountId, claimId);
    }

    @PostMapping("/{claimId}/cancel")
    public ClaimVO cancel(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String claimId) {
        return claimService.cancelMine(accountId, claimId);
    }
}
