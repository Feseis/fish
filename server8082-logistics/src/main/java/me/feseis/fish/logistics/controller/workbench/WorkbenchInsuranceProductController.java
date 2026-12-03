package me.feseis.fish.logistics.controller.workbench;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.InsuranceProductAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceProductAdminVO;
import me.feseis.fish.logistics.vo.workbench.admin.InsuranceProductSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchItemsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端运输保障套餐。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchInsuranceProductController {

    private final InsuranceProductAdminService service;
    private final WorkbenchAuditService auditService;

    @GetMapping("/insurance-products")
    public WorkbenchItemsVO<InsuranceProductAdminVO> list() {
        List<InsuranceProductAdminVO> items = service.list();
        return new WorkbenchItemsVO<>(items);
    }

    @PostMapping("/insurance-products")
    public InsuranceProductAdminVO create(
            @RequestBody InsuranceProductSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        InsuranceProductAdminVO vo = service.create(req);
        auditService.record(phone, name, "INSURANCE_PRODUCT_CREATE", "INSURANCE_PRODUCT",
                String.valueOf(vo.insuranceProductId()),
                "新增套餐 " + vo.productName() + "：保额 " + vo.coverageAmount()
                        + " / 保费 " + vo.premiumAmount());
        return vo;
    }

    @PutMapping("/insurance-products/{insuranceProductId}")
    public InsuranceProductAdminVO update(
            @PathVariable long insuranceProductId,
            @RequestBody InsuranceProductSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        InsuranceProductAdminVO vo = service.update(insuranceProductId, req);
        auditService.record(phone, name, "INSURANCE_PRODUCT_UPDATE", "INSURANCE_PRODUCT",
                String.valueOf(insuranceProductId),
                "编辑套餐 " + vo.productName() + "：保额 " + vo.coverageAmount()
                        + " / 保费 " + vo.premiumAmount());
        return vo;
    }

    @PostMapping("/insurance-products/{insuranceProductId}/enabled")
    public InsuranceProductAdminVO setEnabled(
            @PathVariable long insuranceProductId,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        InsuranceProductAdminVO vo = service.setEnabled(insuranceProductId, req.enabled());
        boolean enabled = vo.enabled() != null && vo.enabled() == 1;
        auditService.record(phone, name,
                enabled ? "INSURANCE_PRODUCT_ENABLE" : "INSURANCE_PRODUCT_DISABLE",
                "INSURANCE_PRODUCT", String.valueOf(insuranceProductId),
                (enabled ? "启用套餐 " : "停用套餐 ") + vo.productName());
        return vo;
    }
}
