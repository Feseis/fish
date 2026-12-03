package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.InsuranceProductMapper;
import me.feseis.fish.logistics.mapper.WaybillInsuranceMapper;
import me.feseis.fish.logistics.mapper.model.InsuranceProductRow;
import me.feseis.fish.logistics.mapper.model.WaybillInsuranceRow;
import me.feseis.fish.logistics.vo.insurance.InsuranceProductVO;
import me.feseis.fish.logistics.vo.insurance.InsuranceQuoteRespVO;
import me.feseis.fish.logistics.vo.insurance.WaybillInsuranceVO;
import org.springframework.stereotype.Service;

/**
 * 运输保障：可选套餐、试算与下单投保。
 */
@Service
@RequiredArgsConstructor
public class InsuranceService {

    private static final int STATUS_ACTIVE = 1;

    private final InsuranceProductMapper productMapper;
    private final WaybillInsuranceMapper insuranceMapper;

    public List<InsuranceProductVO> listEnabled() {
        return productMapper.listEnabled().stream()
                .map(InsuranceService::toProductVO)
                .toList();
    }

    public InsuranceQuoteRespVO quote(Long insuranceProductId) {
        InsuranceProductRow product = requireEnabled(insuranceProductId);
        return new InsuranceQuoteRespVO(product.getInsuranceProductId(), product.getProductName(),
                product.getCoverageAmount(), product.getPremiumAmount());
    }

    public InsuranceProductRow requireEnabled(Long insuranceProductId) {
        if (insuranceProductId == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "保障套餐不能为空");
        }
        return productMapper.findEnabledById(insuranceProductId)
                .orElseThrow(() -> BizException.of(ErrorCode.INSURANCE_PRODUCT_MISSING,
                        "insuranceProductId=" + insuranceProductId));
    }

    /** 下单时写入保障单快照，保费与保额此后不随套餐修改。 */
    public WaybillInsuranceVO insure(String waybillId, InsuranceProductRow product,
                                     LocalDateTime insuredAt) {
        WaybillInsuranceRow row = new WaybillInsuranceRow();
        row.setWaybillInsuranceId(UUID.randomUUID().toString());
        row.setWaybillId(waybillId);
        row.setInsuranceProductId(product.getInsuranceProductId());
        row.setProductNameSnapshot(product.getProductName());
        row.setCoverageAmount(product.getCoverageAmount());
        row.setPremiumAmount(product.getPremiumAmount());
        row.setStatus(STATUS_ACTIVE);
        row.setInsuredAt(insuredAt);
        insuranceMapper.insert(row);
        return toVO(row);
    }

    public Optional<WaybillInsuranceVO> findByWaybillId(String waybillId) {
        return insuranceMapper.findByWaybillId(waybillId).map(InsuranceService::toVO);
    }

    private static InsuranceProductVO toProductVO(InsuranceProductRow row) {
        return new InsuranceProductVO(row.getInsuranceProductId(), row.getProductName(),
                row.getCoverageAmount(), row.getPremiumAmount());
    }

    private static WaybillInsuranceVO toVO(WaybillInsuranceRow row) {
        return new WaybillInsuranceVO(row.getInsuranceProductId(), row.getProductNameSnapshot(),
                row.getCoverageAmount(), row.getPremiumAmount(), row.getStatus());
    }
}
