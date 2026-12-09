package me.feseis.fish.logistics.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.DeliveryTaskStaffService;
import me.feseis.fish.logistics.vo.workbench.BatchDeliveryRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快递员派送任务：列表、详情、开始与结束。
 */
@RestController
@RequestMapping("/logistics/staff/delivery-tasks")
@RequiredArgsConstructor
public class StaffDeliveryTaskController {

    private final DeliveryTaskStaffService deliveryTaskStaffService;

    @GetMapping
    public List<DeliveryTaskVO> list(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return deliveryTaskStaffService.list(accountId);
    }

    @GetMapping("/{deliveryTaskId}")
    public DeliveryTaskVO detail(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String deliveryTaskId) {
        return deliveryTaskStaffService.detail(accountId, deliveryTaskId);
    }

    @PostMapping("/{deliveryTaskId}/start")
    public DeliveryTaskVO start(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String deliveryTaskId) {
        return deliveryTaskStaffService.start(accountId, deliveryTaskId);
    }

    @PostMapping("/{deliveryTaskId}/finish")
    public DeliveryTaskVO finish(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String deliveryTaskId) {
        return deliveryTaskStaffService.finish(accountId, deliveryTaskId);
    }

    /** 演示入口：一键签收任务内所有未处理票并结束任务。 */
    @PostMapping("/{deliveryTaskId}/batch-deliver")
    public BatchDeliveryRespVO batchDeliver(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String deliveryTaskId) {
        return deliveryTaskStaffService.batchDeliver(accountId, deliveryTaskId);
    }
}
