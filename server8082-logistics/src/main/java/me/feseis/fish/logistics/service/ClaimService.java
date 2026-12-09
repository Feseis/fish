package me.feseis.fish.logistics.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.client.LogisticsSmsClient;
import me.feseis.fish.logistics.client.PaymentClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.ClaimMapper;
import me.feseis.fish.logistics.mapper.WaybillExceptionMapper;
import me.feseis.fish.logistics.mapper.WaybillInsuranceMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.ClaimRow;
import me.feseis.fish.logistics.mapper.model.WaybillExceptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillInsuranceRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.support.ClaimEvidenceStorage;
import me.feseis.fish.logistics.support.ClaimNoGenerator;
import me.feseis.fish.logistics.vo.claim.ClaimAuditReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimCoverageInfo;
import me.feseis.fish.logistics.vo.claim.ClaimCreateReqVO;
import me.feseis.fish.logistics.vo.claim.ClaimPrecheckRespVO;
import me.feseis.fish.logistics.vo.claim.ClaimVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.payment.api.dto.ClaimPayoutRespDTO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 理赔：申请、我的理赔、撤销，以及管理端审核。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_WAIT_PAYOUT = 1;
    private static final int STATUS_REJECTED = 3;
    private static final int STATUS_CANCELLED = 4;

    private static final int SOURCE_APP = 1;
    private static final int SOURCE_ADMIN = 2;

    private static final int INSURANCE_ACTIVE = 1;
    private static final int REASON_BROKEN = 5;
    private static final int REASON_LOST = 10;
    private static final int CLAIM_TYPE_LOST = 1;
    private static final int COVERAGE_SOURCE_INSURANCE = 1;
    private static final int COVERAGE_SOURCE_BASE = 2;
    private static final BigDecimal BASE_LIABILITY_MULTIPLIER = new BigDecimal("7");
    private static final BigDecimal BASE_LIABILITY_MAX = new BigDecimal("1000.00");
    private static final BigDecimal MIN_CLAIM_AMOUNT = new BigDecimal("0.01");

    private final ClaimMapper claimMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillInsuranceMapper insuranceMapper;
    private final WaybillExceptionMapper exceptionMapper;
    private final ClaimNoGenerator claimNoGenerator;
    private final ClaimEvidenceStorage evidenceStorage;
    private final PaymentClient paymentClient;
    private final LogisticsSmsClient smsClient;
    private final TransactionTemplate transactionTemplate;

    public ClaimVO createByUser(String accountId, String accountName, ClaimCreateReqVO req) {
        return transactionTemplate.execute(tx -> {
            WaybillRow waybill = lockWaybill(req.waybillId());
            if (!accountId.equals(waybill.getAuthAccountId())) {
                throw BizException.of(ErrorCode.WAYBILL_NOT_FOUND);
            }
            String applicant = firstNonBlank(accountName, waybill.getSenderName());
            return createInternal(waybill, accountId, applicant, SOURCE_APP, req);
        });
    }

    public ClaimVO createByAdmin(String adminName, ClaimCreateReqVO req) {
        return transactionTemplate.execute(tx -> {
            WaybillRow waybill = lockWaybill(req.waybillId());
            String applicant = firstNonBlank(req.applicantName(), waybill.getSenderName());
            return createInternal(waybill, null, applicant, SOURCE_ADMIN, req);
        });
    }

    /** 与取消路径保持同一锁序：先锁运单行，再查/写理赔。 */
    private WaybillRow lockWaybill(String waybillId) {
        return waybillMapper.findByIdForUpdate(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
    }

    public List<ClaimVO> listMine(String accountId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        return claimMapper.listMine(accountId, (safePage - 1) * safeSize, safeSize).stream()
                .map(ClaimService::toVO)
                .toList();
    }

    public ClaimVO getMine(String accountId, String claimId) {
        ClaimRow row = claimMapper.findById(claimId)
                .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
        if (row.getAuthAccountId() == null || !row.getAuthAccountId().equals(accountId)) {
            throw BizException.of(ErrorCode.CLAIM_NOT_FOUND);
        }
        return toVO(row);
    }

    public ClaimVO cancelMine(String accountId, String claimId) {
        return transactionTemplate.execute(tx -> {
            ClaimRow row = claimMapper.lockById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            ClaimRow detail = claimMapper.findById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            if (detail.getAuthAccountId() == null
                    || !detail.getAuthAccountId().equals(accountId)) {
                throw BizException.of(ErrorCode.CLAIM_NOT_FOUND);
            }
            if (row.getStatus() == null || row.getStatus() != STATUS_PENDING) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "只有待审核理赔可以撤销");
            }
            claimMapper.markCancelled(claimId, "用户撤销");
            return toVO(claimMapper.findById(claimId).orElseThrow());
        });
    }

    public WorkbenchPageVO<ClaimVO> listAdmin(Integer status, String keyword, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        List<ClaimVO> items = claimMapper.listAdmin(status, keyword,
                        (safePage - 1) * safeSize, safeSize).stream()
                .map(ClaimService::toVO)
                .toList();
        long total = claimMapper.countAdmin(status, keyword);
        return new WorkbenchPageVO<>(items, total, safePage, safeSize);
    }

    public ClaimVO latestByWaybillId(String waybillId) {
        return claimMapper.findLatestByWaybillId(waybillId).map(ClaimService::toVO).orElse(null);
    }

    public ClaimVO getAdmin(String claimId) {
        return toVO(claimMapper.findById(claimId)
                .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND)));
    }

    public ClaimVO approve(String claimId, String operatorName, ClaimAuditReqVO req) {
        return transactionTemplate.execute(tx -> {
            ClaimRow locked = claimMapper.lockById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            if (locked.getStatus() == null || locked.getStatus() != STATUS_PENDING) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "只有待审核理赔可以审核");
            }
            ClaimRow detail = claimMapper.findById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            BigDecimal max = detail.getLossAmount().min(detail.getCoverageAmount());
            if (req.approvedAmount().compareTo(max) > 0) {
                throw BizException.of(ErrorCode.INVALID_PARAM,
                        "核定金额不能超过 " + max.toPlainString() + " 元");
            }
            claimMapper.markApproved(claimId, req.approvedAmount(), operatorName,
                    LocalDateTime.now(), req.remark());
            String waybillId = detail.getWaybillId();
            String amount = formatAmount(req.approvedAmount());
            afterCommit(() -> waybillMapper.findById(waybillId).ifPresent(waybill ->
                    smsClient.sendClaimApprovedNotice(waybill.getSenderPhone(),
                            waybill.getWaybillNo(), amount, waybillId)));
            return toVO(claimMapper.findById(claimId).orElseThrow());
        });
    }

    public ClaimVO reject(String claimId, String operatorName, String reason) {
        return transactionTemplate.execute(tx -> {
            ClaimRow locked = claimMapper.lockById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            if (locked.getStatus() == null || locked.getStatus() != STATUS_PENDING) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "只有待审核理赔可以驳回");
            }
            claimMapper.markRejected(claimId, operatorName, LocalDateTime.now(), reason);
            String waybillId = locked.getWaybillId();
            String rejectReason = reason == null ? "" : reason;
            afterCommit(() -> waybillMapper.findById(waybillId).ifPresent(waybill ->
                    smsClient.sendClaimRejectedNotice(waybill.getSenderPhone(),
                            waybill.getWaybillNo(), rejectReason, waybillId)));
            return toVO(claimMapper.findById(claimId).orElseThrow());
        });
    }

    /**
     * 管理端赔付：短事务锁行校验 → 事务外调支付（按 claimId 幂等）→ 短事务回写已赔付。
     * 支付失败不改变理赔状态，重试复用同一 claimId。
     */
    public ClaimVO payout(String claimId, String operatorName) {
        PayoutInput input = transactionTemplate.execute(tx -> {
            ClaimRow locked = claimMapper.lockById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            if (Integer.valueOf(2).equals(locked.getStatus())) {
                return null;
            }
            if (locked.getStatus() == null || locked.getStatus() != STATUS_WAIT_PAYOUT) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "只有待赔付理赔可以赔付");
            }
            ClaimRow detail = claimMapper.findById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            BigDecimal approved = detail.getApprovedAmount();
            if (approved == null || approved.signum() <= 0
                    || locked.getApprovedAmount() == null
                    || approved.compareTo(locked.getApprovedAmount()) != 0) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "核定金额不一致，请刷新后重试");
            }
            return new PayoutInput(detail.getClaimNo(), detail.getWaybillId(), approved);
        });
        if (input == null) {
            return toVO(claimMapper.findById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND)));
        }

        ClaimPayoutRespDTO payout = paymentClient.payoutClaim(claimId, input.claimNo(),
                input.waybillId(), input.amount());
        if (!Integer.valueOf(2).equals(payout.status())) {
            throw BizException.of(ErrorCode.PAYMENT_UNAVAILABLE, "赔付未完成");
        }

        return transactionTemplate.execute(tx -> {
            ClaimRow locked = claimMapper.lockById(claimId)
                    .orElseThrow(() -> BizException.of(ErrorCode.CLAIM_NOT_FOUND));
            if (Integer.valueOf(2).equals(locked.getStatus())) {
                return toVO(claimMapper.findById(claimId).orElseThrow());
            }
            if (locked.getStatus() == null || locked.getStatus() != STATUS_WAIT_PAYOUT) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "只有待赔付理赔可以赔付");
            }
            if (locked.getApprovedAmount() == null
                    || locked.getApprovedAmount().compareTo(input.amount()) != 0) {
                throw BizException.of(ErrorCode.CLAIM_STATUS_INVALID, "核定金额已变更，请重新核对");
            }
            claimMapper.markPaid(claimId, payout.payoutNo(), LocalDateTime.now());
            insuranceMapper.markClaimed(input.waybillId());
            String amount = formatAmount(input.amount());
            String payoutNo = payout.payoutNo();
            String waybillId = input.waybillId();
            afterCommit(() -> waybillMapper.findById(waybillId).ifPresent(waybill ->
                    smsClient.sendClaimPaidNotice(waybill.getSenderPhone(),
                            waybill.getWaybillNo(), amount, payoutNo, waybillId)));
            return toVO(claimMapper.findById(claimId).orElseThrow());
        });
    }

    private ClaimVO createInternal(WaybillRow waybill, String accountId, String applicant,
                                   int source, ClaimCreateReqVO req) {
        ClaimEvaluation evaluation = evaluate(waybill);
        if (!evaluation.eligible()) {
            throw BizException.of(evaluation.errorCode(), evaluation.message());
        }
        if (!evaluation.allowedClaimTypes().contains(req.claimType())) {
            throw BizException.of(ErrorCode.CLAIM_NOT_ELIGIBLE,
                    "未购买运输保障仅支持丢失理赔");
        }

        String claimId = UUID.randomUUID().toString();
        ClaimRow row = new ClaimRow();
        row.setClaimId(claimId);
        row.setClaimNo(claimNoGenerator.next());
        row.setWaybillId(waybill.getWaybillId());
        row.setWaybillInsuranceId(evaluation.insurance() == null
                ? null : evaluation.insurance().getWaybillInsuranceId());
        row.setAuthAccountId(accountId);
        row.setApplicantName(applicant == null || applicant.isBlank() ? "寄件人" : applicant);
        row.setSource(source);
        row.setClaimType(req.claimType());
        row.setLossAmount(req.lossAmount());
        row.setClaimReason(req.claimReason());
        String evidencePaths = evidenceStorage.storeAll(claimId, req.evidencePhotos());
        row.setEvidencePaths(evidencePaths);
        row.setCoverageAmount(evaluation.coverageAmount());
        row.setStatus(STATUS_PENDING);
        try {
            claimMapper.insert(row);
        } catch (DuplicateKeyException e) {
            // 并发申请由 uk_claim_blocking_waybill 兜底，已落盘凭证同步清理
            evidenceStorage.deleteAll(evidencePaths);
            throw BizException.of(ErrorCode.CLAIM_DUPLICATED);
        }
        String senderPhone = waybill.getSenderPhone();
        String waybillNo = waybill.getWaybillNo();
        String claimNo = row.getClaimNo();
        String waybillId = waybill.getWaybillId();
        afterCommit(() -> smsClient.sendClaimSubmittedNotice(senderPhone, waybillNo, claimNo,
                waybillId));
        return toVO(claimMapper.findById(claimId).orElseThrow());
    }

    /** 供运单详情展示：是否可理赔、赔付来源与上限。 */
    public ClaimCoverageInfo claimCoverageInfo(WaybillRow waybill) {
        ClaimEvaluation evaluation = evaluate(waybill);
        return new ClaimCoverageInfo(evaluation.eligible(), evaluation.coverageSource(),
                evaluation.coverageAmount(), evaluation.allowedClaimTypes());
    }

    /** 管理端代录预检：按运单号返回摘要与可理赔资格，与创建共用同一套判断。 */
    public ClaimPrecheckRespVO precheck(String waybillNo) {
        if (waybillNo == null || waybillNo.isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "运单号不能为空");
        }
        WaybillRow waybill = waybillMapper.findByNo(waybillNo.trim())
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        ClaimEvaluation evaluation = evaluate(waybill);
        boolean insured = evaluation.insurance() != null
                && Integer.valueOf(INSURANCE_ACTIVE).equals(evaluation.insurance().getStatus());
        return new ClaimPrecheckRespVO(
                waybill.getWaybillId(), waybill.getWaybillNo(),
                waybill.getSenderName(), waybill.getReceiverName(),
                waybill.getStatus(),
                waybill.getBizStatus() == null ? 0 : waybill.getBizStatus(),
                waybill.getExceptionStatus() == null ? 0 : waybill.getExceptionStatus(),
                evaluation.exceptionReasonId(), waybill.getPayStatus(),
                insured, evaluation.coverageSource(), evaluation.coverageAmount(),
                evaluation.allowedClaimTypes(), evaluation.eligible(), evaluation.message());
    }

    /** 统一资格判断：创建理赔与工作台预检共用，避免两处规则漂移。 */
    private ClaimEvaluation evaluate(WaybillRow waybill) {
        int bizStatus = waybill.getBizStatus() == null ? 0 : waybill.getBizStatus();
        if (bizStatus != 0) {
            return reject("已取消或退回的运单不能理赔", null);
        }
        int payStatus = waybill.getPayStatus() == null ? 0 : waybill.getPayStatus();
        if (payStatus != 1 && payStatus != 2) {
            return reject("运单尚未完成支付", null);
        }
        if (waybill.getExceptionStatus() == null || waybill.getExceptionStatus() != 1) {
            return reject("运单未登记丢失或破损异常", null);
        }
        WaybillExceptionRow exception = exceptionMapper.findLatestByWaybillId(waybill.getWaybillId())
                .orElse(null);
        if (exception == null) {
            return reject("异常记录缺失，无法理赔", null);
        }
        Integer reasonId = exception.getExceptionReasonId();
        int reason = reasonId == null ? 0 : reasonId;
        if (reason != REASON_LOST && reason != REASON_BROKEN) {
            return reject("当前异常类型不支持理赔", reasonId);
        }

        WaybillInsuranceRow insurance = insuranceMapper.findByWaybillId(waybill.getWaybillId())
                .orElse(null);
        if (insurance != null) {
            if (insurance.getStatus() == null || insurance.getStatus() != INSURANCE_ACTIVE) {
                return reject("运输保障已失效", reasonId);
            }
            if (claimMapper.countBlockingByWaybillId(waybill.getWaybillId()) > 0) {
                return duplicate(reasonId);
            }
            return new ClaimEvaluation(true, null, null, insurance,
                    insurance.getCoverageAmount(), COVERAGE_SOURCE_INSURANCE,
                    List.of(1, 2, 3), reasonId);
        }

        if (reason != REASON_LOST) {
            return reject("未购买运输保障仅支持丢失理赔", reasonId);
        }
        if (claimMapper.countBlockingByWaybillId(waybill.getWaybillId()) > 0) {
            return duplicate(reasonId);
        }
        BigDecimal baseCoverage = baseLiabilityCap(waybill);
        if (baseCoverage.compareTo(MIN_CLAIM_AMOUNT) < 0) {
            return reject("运单运费异常，无法计算基础责任赔付", reasonId);
        }
        return new ClaimEvaluation(true, null, null, null,
                baseCoverage, COVERAGE_SOURCE_BASE,
                List.of(CLAIM_TYPE_LOST), reasonId);
    }

    private static ClaimEvaluation reject(String message, Integer reasonId) {
        return new ClaimEvaluation(false, ErrorCode.CLAIM_NOT_ELIGIBLE, message,
                null, null, 0, List.of(), reasonId);
    }

    private static ClaimEvaluation duplicate(Integer reasonId) {
        return new ClaimEvaluation(false, ErrorCode.CLAIM_DUPLICATED,
                "该运单已有进行中或已赔付的理赔", null, null, 0, List.of(), reasonId);
    }

    /** 基础承运责任上限：运费七倍，单票最高 1000 元。 */
    private static BigDecimal baseLiabilityCap(WaybillRow waybill) {
        BigDecimal freight = waybill.getFreightAmount() == null
                ? BigDecimal.ZERO : waybill.getFreightAmount();
        return freight.multiply(BASE_LIABILITY_MULTIPLIER)
                .min(BASE_LIABILITY_MAX)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private static ClaimVO toVO(ClaimRow row) {
        Integer coverageSource = row.getWaybillInsuranceId() == null
                ? COVERAGE_SOURCE_BASE : COVERAGE_SOURCE_INSURANCE;
        return new ClaimVO(row.getClaimId(), row.getClaimNo(), row.getWaybillId(),
                row.getWaybillNo(), row.getApplicantName(), row.getSource(), row.getClaimType(),
                row.getLossAmount(), row.getClaimReason(), row.getEvidencePaths(),
                row.getCoverageAmount(), coverageSource, row.getApprovedAmount(), row.getStatus(),
                row.getAuditOperatorName(), row.getAuditedAt(), row.getAuditRemark(),
                row.getPayoutNo(), row.getPaidAt(), row.getCreatedAt());
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    /** 短信为旁路通知：事务提交后发送，异常只记日志，不影响已提交结果。 */
    private void afterCommit(Runnable action) {
        Runnable safe = () -> {
            try {
                action.run();
            } catch (RuntimeException e) {
                log.warn("理赔短信通知发送失败", e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    safe.run();
                }
            });
        } else {
            safe.run();
        }
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** 已被进行中或已完成的理赔占用时，禁止取消/退回。 */
    public boolean hasBlockingClaim(String waybillId) {
        return claimMapper.countBlockingByWaybillId(waybillId) > 0;
    }

    /** 事务内校验结果，供事务外调用支付。 */
    private record PayoutInput(String claimNo, String waybillId, BigDecimal amount) {
    }

    /** 理赔资格判断结果：保障单、赔付上限、来源与允许的理赔类型。 */
    private record ClaimEvaluation(
            boolean eligible,
            ErrorCode errorCode,
            String message,
            WaybillInsuranceRow insurance,
            BigDecimal coverageAmount,
            int coverageSource,
            List<Integer> allowedClaimTypes,
            Integer exceptionReasonId
    ) {
    }
}
