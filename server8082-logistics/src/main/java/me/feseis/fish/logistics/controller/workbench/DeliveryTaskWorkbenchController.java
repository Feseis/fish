package me.feseis.fish.logistics.controller.workbench;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.DeliveryTaskService;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.vo.workbench.DeliveryCourierVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryPlanRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskCreateRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskListRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端派送任务：候选快递员、自动规划预览、生成、列表、详情与作废。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class DeliveryTaskWorkbenchController {

    private final DeliveryTaskService deliveryTaskService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/sites/{siteCode}/delivery-couriers")
    public List<DeliveryCourierVO> couriers(@PathVariable String siteCode) {
        return deliveryTaskService.couriers(siteCode);
    }

    @GetMapping("/sites/{siteCode}/delivery-plan")
    public DeliveryPlanRespVO plan(@PathVariable String siteCode) {
        return deliveryTaskService.plan(siteCode);
    }

    @PostMapping("/sites/{siteCode}/delivery-tasks")
    public DeliveryTaskCreateRespVO create(
            @PathVariable String siteCode,
            @RequestAttribute(value = WorkbenchAdminInterceptor.ATTR_PHONE, required = false)
                    String phone,
            @RequestAttribute(value = WorkbenchAdminInterceptor.ATTR_NAME, required = false)
                    String name) {
        return deliveryTaskService.create(siteCode, operatorName(name, phone));
    }

    @GetMapping("/sites/{siteCode}/delivery-tasks")
    public DeliveryTaskListRespVO list(
            @PathVariable String siteCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return deliveryTaskService.list(siteCode, status, keyword, page, size);
    }

    @GetMapping("/delivery-tasks/{deliveryTaskId}")
    public DeliveryTaskVO detail(@PathVariable String deliveryTaskId) {
        return deliveryTaskService.detail(deliveryTaskId);
    }

    @PostMapping("/delivery-tasks/{deliveryTaskId}/void")
    public DeliveryTaskVO voidTask(
            @PathVariable String deliveryTaskId,
            @RequestBody(required = false) VoidReq req,
            @RequestAttribute(value = WorkbenchAdminInterceptor.ATTR_PHONE, required = false)
                    String phone,
            @RequestAttribute(value = WorkbenchAdminInterceptor.ATTR_NAME, required = false)
                    String name) {
        DeliveryTaskVO task = deliveryTaskService.voidTask(deliveryTaskId);
        String reason = req == null || req.reason() == null || req.reason().isBlank()
                ? "未填写" : req.reason().trim();
        auditService.record(phone, name, "DELIVERY_TASK_VOID", "DELIVERY_TASK",
                deliveryTaskId, "任务 " + task.deliveryTaskNo() + " 作废，原因：" + reason);
        return task;
    }

    private static String operatorName(String name, String phone) {
        return name == null || name.isBlank() ? phone : name;
    }

    public record VoidReq(String reason) {
    }
}
