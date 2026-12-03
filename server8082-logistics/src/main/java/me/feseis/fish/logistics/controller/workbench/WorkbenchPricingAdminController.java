package me.feseis.fish.logistics.controller.workbench;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.PricingAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceRuleCreateReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceRuleVO;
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
 * 管理端运费规则与保价规则。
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

    @GetMapping("/insurance-rules")
    public WorkbenchItemsVO<InsuranceRuleVO> listInsuranceRules() {
        List<InsuranceRuleVO> items = pricingService.listInsuranceRules();
        return new WorkbenchItemsVO<>(items);
    }

    @PostMapping("/insurance-rules")
    public InsuranceRuleVO createInsuranceRule(
            @RequestBody InsuranceRuleCreateReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        InsuranceRuleVO rule = pricingService.createInsuranceRule(req);
        auditService.record(phone, name, "INSURANCE_RULE_CREATE", "INSURANCE_RULE",
                String.valueOf(rule.insuranceRuleId()),
                "新增：费率 " + rule.rate() + " / 最低费 " + rule.minFee() + "元");
        return rule;
    }

    @PostMapping("/insurance-rules/{insuranceRuleId}/enabled")
    public InsuranceRuleVO setInsuranceRuleEnabled(
            @PathVariable long insuranceRuleId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        InsuranceRuleVO rule = pricingService.setInsuranceRuleEnabled(insuranceRuleId, req.enabled());
        boolean enabled = rule.enabled() != null && rule.enabled() == 1;
        auditService.record(phone, name, enabled ? "INSURANCE_RULE_ENABLE" : "INSURANCE_RULE_DISABLE",
                "INSURANCE_RULE", String.valueOf(insuranceRuleId),
                (enabled ? "启用保价规则 " : "停用保价规则 ") + insuranceRuleId);
        return rule;
    }
}
