package me.feseis.fish.logistics.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.vo.price.PriceQuoteReqVO;
import me.feseis.fish.logistics.vo.price.PriceQuoteRespVO;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.PricingMapper;
import me.feseis.fish.logistics.mapper.model.PriceRuleRow;
import me.feseis.fish.logistics.support.FreightRelationResolver;
import org.springframework.stereotype.Service;

/**
 * 运费试算。只算运输费，不落库；运输保障由 {@link InsuranceService} 单独试算。
 */
@Service
@RequiredArgsConstructor
public class PriceQuoteService {

    private final PricingMapper pricingMapper;

    public PriceQuoteRespVO quote(PriceQuoteReqVO req) {
        int relationId = FreightRelationResolver.resolve(req.senderAdcode(), req.receiverAdcode());

        PriceRuleRow priceRule = pricingMapper.findEnabledPriceRule(relationId)
                .orElseThrow(() -> BizException.of(ErrorCode.PRICE_RULE_MISSING,
                        "freight_relation_id=" + relationId));

        BigDecimal freight = calcFreight(priceRule, req.itemWeight());
        return new PriceQuoteRespVO(relationId, priceRule.getPriceRuleId(), freight, freight);
    }

    private BigDecimal calcFreight(PriceRuleRow rule, BigDecimal weight) {
        if (weight.compareTo(rule.getFirstWeight()) <= 0) {
            return rule.getFirstPrice().setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal overWeight = weight.subtract(rule.getFirstWeight());
        BigDecimal units = overWeight.divide(rule.getExtraUnit(), 0, RoundingMode.CEILING);
        BigDecimal extra = units.multiply(rule.getExtraPrice());
        return rule.getFirstPrice().add(extra).setScale(2, RoundingMode.HALF_UP);
    }
}
