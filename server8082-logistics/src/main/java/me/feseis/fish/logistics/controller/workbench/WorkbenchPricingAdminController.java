package me.feseis.fish.logistics.controller.workbench;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.PricingAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.PriceRuleCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.PriceRuleVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchItemsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端运费规则。运输保障套餐见 {@link WorkbenchInsuranceProductController}。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchPricingAdminController {

    private final PricingAdminService pricingService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/price-rules")
    public WorkbenchItemsVO<PriceRuleVO> listPriceRules() {
        List<PriceRuleVO> items = pricingService.listPriceRules();
        return new WorkbenchItemsVO<>(items);
    }

    @PostMapping("/price-rules")
    public PriceRuleVO createPriceRule(
            @RequestBody PriceRuleCreateReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        PriceRuleVO rule = pricingService.createPriceRule(req);
        auditService.record(phone, name, "PRICE_RULE_CREATE", "PRICE_RULE",
                String.valueOf(rule.priceRuleId()),
                "新增 " + rule.relationName() + "：首重 " + rule.firstWeight() + "kg / "
                        + rule.firstPrice() + "元");
        return rule;
    }

    @PostMapping("/price-rules/{priceRuleId}/enabled")
    public PriceRuleVO setPriceRuleEnabled(
            @PathVariable long priceRuleId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        PriceRuleVO rule = pricingService.setPriceRuleEnabled(priceRuleId, req.enabled());
        boolean enabled = rule.enabled() != null && rule.enabled() == 1;
        auditService.record(phone, name, enabled ? "PRICE_RULE_ENABLE" : "PRICE_RULE_DISABLE",
                "PRICE_RULE", String.valueOf(priceRuleId),
                (enabled ? "启用 " : "停用 ") + rule.relationName());
        return rule;
    }
}
