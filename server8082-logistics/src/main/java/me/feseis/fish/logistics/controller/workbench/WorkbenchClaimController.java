package me.feseis.fish.logistics.controller.workbench;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.ClaimService;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.support.ClaimEvidenceStorage;
import me.feseis.fish.logistics.vo.claim.ClaimAuditReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimCreateReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimPrecheckRespVO;
import me.feseis.fish.logistics.vo.claim.ClaimRejectReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import org.springframework.http.MediaType;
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
 * 管理端理赔：列表、详情、代录、审核通过/驳回。赔付在第 3 轮接入。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchClaimController {

    private final ClaimService claimService;
    private final ClaimEvidenceStorage evidenceStorage;
    private final WorkbenchAuditService auditService;

    @GetMapping("/claims")
    public WorkbenchPageVO<ClaimVO> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return claimService.listAdmin(status, keyword, page, size);
    }

    /** 代录预检：按运单号返回摘要、保障/基础责任与可理赔类型。 */
    @GetMapping("/claims/precheck")
    public ClaimPrecheckRespVO precheck(@RequestParam String waybillNo) {
        return claimService.precheck(waybillNo);
    }

    @GetMapping("/claims/{claimId}")
    public ClaimVO detail(@PathVariable String claimId) {
        return claimService.getAdmin(claimId);
    }

    @GetMapping("/claims/{claimId}/evidence/{index}")
    public ResponseEntity<byte[]> evidence(@PathVariable String claimId,
                                           @PathVariable int index) {
        ClaimVO claim = claimService.getAdmin(claimId);
        String paths = claim.evidencePaths();
        if (paths == null || paths.isBlank()) {
            return ResponseEntity.notFound().build();
        }
        String[] parts = paths.split(",");
        if (index < 0 || index >= parts.length) {
            return ResponseEntity.notFound().build();
        }
        byte[] bytes = evidenceStorage.load(parts[index].trim());
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(bytes);
    }

    @PostMapping("/claims")
    public ClaimVO create(
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name,
            @Valid @RequestBody ClaimCreateReqVO req) {
        ClaimVO claim = claimService.createByAdmin(name, req);
        auditService.record(phone, name, "CLAIM_CREATE", "CLAIM", claim.claimId(),
                "代录理赔 " + claim.claimNo() + "：运单 " + claim.waybillNo());
        return claim;
    }

    @PostMapping("/claims/{claimId}/approve")
    public ClaimVO approve(
            @PathVariable String claimId,
            @Valid @RequestBody ClaimAuditReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        ClaimVO claim = claimService.approve(claimId, name, req);
        auditService.record(phone, name, "CLAIM_APPROVE", "CLAIM", claimId,
                "通过理赔 " + claim.claimNo() + "，核定 " + claim.approvedAmount() + " 元");
        return claim;
    }

    @PostMapping("/claims/{claimId}/payout")
    public ClaimVO payout(
            @PathVariable String claimId,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        ClaimVO claim = claimService.payout(claimId, name);
        auditService.record(phone, name, "CLAIM_PAYOUT", "CLAIM", claimId,
                "赔付理赔 " + claim.claimNo() + "，赔付单 " + claim.payoutNo());
        return claim;
    }

    @PostMapping("/claims/{claimId}/reject")
    public ClaimVO reject(
            @PathVariable String claimId,
            @Valid @RequestBody ClaimRejectReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        ClaimVO claim = claimService.reject(claimId, name, req.reason());
        auditService.record(phone, name, "CLAIM_REJECT", "CLAIM", claimId,
                "驳回理赔 " + claim.claimNo() + "：" + req.reason());
        return claim;
    }
}
