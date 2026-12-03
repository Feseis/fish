package me.feseis.fish.logistics.service.workbench.admin;

import java.math.BigDecimal;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.WorkbenchPricingAdminMapper;
import me.feseis.fish.logistics.mapper.model.PriceRuleAdminRow;
import me.feseis.fish.logistics.vo.workbench.admin.PriceRuleCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.PriceRuleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端运费规则。新增或启用一条规则时，同寄收关系的其余规则自动停用。
 */
@Service
@RequiredArgsConstructor
public class PricingAdminService {

    private final WorkbenchPricingAdminMapper mapper;

    public List<PriceRuleVO> listPriceRules() {
        return mapper.listPriceRules().stream().map(PricingAdminService::toPriceRuleVO).toList();
    }

    @Transactional
    public PriceRuleVO createPriceRule(PriceRuleCreateReqVO req) {
        validatePriceRule(req);
        mapper.disablePriceRulesByRelation(req.freightRelationId());
        PriceRuleAdminRow row = new PriceRuleAdminRow();
        row.setFreightRelationId(req.freightRelationId());
        row.setFirstWeight(req.firstWeight());
        row.setFirstPrice(req.firstPrice());
        row.setExtraUnit(req.extraUnit());
        row.setExtraPrice(req.extraPrice());
        mapper.insertPriceRule(row);
        return requirePriceRule(row.getPriceRuleId());
    }

    @Transactional
    public PriceRuleVO setPriceRuleEnabled(long priceRuleId, Boolean enabled) {
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        PriceRuleAdminRow current = mapper.findPriceRule(priceRuleId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运费规则不存在"));
        if (enabled) {
            mapper.disablePriceRulesByRelation(current.getFreightRelationId());
            mapper.enablePriceRule(priceRuleId);
        } else {
            mapper.disablePriceRule(priceRuleId);
        }
        return requirePriceRule(priceRuleId);
    }

    private PriceRuleVO requirePriceRule(Long priceRuleId) {
        PriceRuleAdminRow row = mapper.findPriceRule(priceRuleId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运费规则不存在"));
        return toPriceRuleVO(row);
    }

    private static void validatePriceRule(PriceRuleCreateReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        Integer relationId = req.freightRelationId();
        if (relationId == null || relationId < 1 || relationId > 3) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "寄收关系只能是 1 同城 / 2 省内 / 3 跨省");
        }
        requirePositive(req.firstWeight(), "首重");
        requirePositive(req.firstPrice(), "首价");
        requirePositive(req.extraUnit(), "续重单位");
        requirePositive(req.extraPrice(), "续重价格");
    }

    private static void requirePositive(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, label + "必须大于 0");
        }
    }

    private static PriceRuleVO toPriceRuleVO(PriceRuleAdminRow row) {
        return new PriceRuleVO(row.getPriceRuleId(), row.getFreightRelationId(), row.getRelationName(),
                row.getFirstWeight(), row.getFirstPrice(), row.getExtraUnit(), row.getExtraPrice(),
                row.getEnabled(), row.getCreatedAt());
    }
}
