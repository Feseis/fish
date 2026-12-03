package me.feseis.fish.logistics.service.workbench.admin;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.InsuranceProductMapper;
import me.feseis.fish.logistics.mapper.model.InsuranceProductRow;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceProductAdminVO;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceProductSaveReqVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端运输保障套餐。
 */
@Service
@RequiredArgsConstructor
public class InsuranceProductAdminService {

    private final InsuranceProductMapper mapper;

    public List<InsuranceProductAdminVO> list() {
        return mapper.listAll().stream().map(InsuranceProductAdminService::toVO).toList();
    }

    @Transactional
    public InsuranceProductAdminVO create(InsuranceProductSaveReqVO req) {
        validate(req);
        mapper.findByName(req.productName().trim()).ifPresent(existing -> {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "套餐名已存在");
        });
        InsuranceProductRow row = new InsuranceProductRow();
        apply(row, req);
        mapper.insert(row);
        return require(row.getInsuranceProductId());
    }

    @Transactional
    public InsuranceProductAdminVO update(long insuranceProductId, InsuranceProductSaveReqVO req) {
        validate(req);
        InsuranceProductRow current = mapper.findById(insuranceProductId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "保障套餐不存在"));
        mapper.findByName(req.productName().trim()).ifPresent(existing -> {
            if (!existing.getInsuranceProductId().equals(current.getInsuranceProductId())) {
                throw BizException.of(ErrorCode.DATA_CONFLICT, "套餐名已存在");
            }
        });
        apply(current, req);
        mapper.update(current);
        return require(insuranceProductId);
    }

    @Transactional
    public InsuranceProductAdminVO setEnabled(long insuranceProductId, Boolean enabled) {
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        mapper.findById(insuranceProductId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "保障套餐不存在"));
        mapper.setEnabled(insuranceProductId, enabled ? 1 : 0);
        return require(insuranceProductId);
    }

    private InsuranceProductAdminVO require(long insuranceProductId) {
        return mapper.findById(insuranceProductId)
                .map(InsuranceProductAdminService::toVO)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "保障套餐不存在"));
    }

    private static void apply(InsuranceProductRow row, InsuranceProductSaveReqVO req) {
        row.setProductName(req.productName().trim());
        row.setCoverageAmount(req.coverageAmount());
        row.setPremiumAmount(req.premiumAmount());
        row.setRemark(req.remark());
    }

    private static void validate(InsuranceProductSaveReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        if (req.productName() == null || req.productName().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "套餐名不能为空");
        }
        if (req.coverageAmount() == null || req.coverageAmount().signum() <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "保额必须大于 0");
        }
        if (req.premiumAmount() == null || req.premiumAmount().signum() <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "保费必须大于 0");
        }
    }

    private static InsuranceProductAdminVO toVO(InsuranceProductRow row) {
        return new InsuranceProductAdminVO(row.getInsuranceProductId(), row.getProductName(),
                row.getCoverageAmount(), row.getPremiumAmount(), row.getEnabled(),
                row.getRemark(), row.getCreatedAt());
    }
}
