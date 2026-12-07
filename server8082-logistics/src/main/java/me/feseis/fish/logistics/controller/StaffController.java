package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.BatchPickupService;
import me.feseis.fish.logistics.service.StaffApplyService;
import me.feseis.fish.logistics.service.StaffHandoverService;
import me.feseis.fish.logistics.service.StaffService;
import me.feseis.fish.logistics.vo.staff.BatchPickupRespVO;
import me.feseis.fish.logistics.vo.staff.StaffApplyReqVO;
import me.feseis.fish.logistics.vo.staff.StaffApplyRespVO;
import me.feseis.fish.logistics.vo.staff.StaffHandoverRespVO;
import me.feseis.fish.logistics.vo.staff.StaffMeRespVO;
import me.feseis.fish.logistics.vo.staff.WorkSummaryRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 员工接口：入职申请、当前身份与待揽收任务。需要登录，账号由 AuthInterceptor 注入。
 */
@RestController
@RequestMapping("/logistics/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffApplyService staffApplyService;
    private final StaffService staffService;
    private final StaffHandoverService staffHandoverService;
    private final BatchPickupService batchPickupService;

    @PostMapping("/apply")
    public ResponseEntity<StaffApplyRespVO> apply(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @Valid @RequestBody StaffApplyReqVO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffApplyService.apply(accountId, req));
    }

    /** 当前账号的在职员工信息；App 用它决定是否显示物流入口。 */
    @GetMapping("/me")
    public StaffMeRespVO me(@RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return staffService.me(accountId);
    }

    /** 本网点待揽收列表，只对营业网点快递员开放；keyword 匹配运单号/收件人姓名/手机号。 */
    @GetMapping("/waybills/pickup")
    public List<WaybillDetailRespVO> pickupList(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String keyword) {
        return staffService.pickupList(accountId, page, size, keyword);
    }

    /** 演示隐藏入口：一键揽收本网点全部待揽收，跳过发货码与照片。 */
    @PostMapping("/waybills/pickup/all")
    public BatchPickupRespVO pickupAll(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return batchPickupService.pickupAll(accountId);
    }

    /** 本网点待派送列表，只对营业网点快递员开放。 */
    @GetMapping("/waybills/delivery")
    public List<WaybillDetailRespVO> deliveryList(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return staffService.deliveryList(accountId, page, size);
    }

    /** 本网点待退回签收列表，只对营业网点快递员开放。 */
    @GetMapping("/waybills/return-sign")
    public List<WaybillDetailRespVO> returnSignList(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return staffService.returnSignList(accountId);
    }

    /** 司机交接单列表；scope=active 默认只看待发/在途，history 看已到达/已作废。 */
    @GetMapping("/handovers")
    public List<StaffHandoverRespVO> handovers(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestParam(defaultValue = "active") String scope,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return staffHandoverService.list(accountId, scope, keyword, page, size);
    }

    /** 员工工作摘要：待揽收、派送任务、待退回签收、进行中交接单。 */
    @GetMapping("/work-summary")
    public WorkSummaryRespVO workSummary(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return staffService.workSummary(accountId);
    }

    /** 司机交接单详情与清单。 */
    @GetMapping("/handovers/{handoverId}")
    public StaffHandoverRespVO handover(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String handoverId) {
        return staffHandoverService.detail(accountId, handoverId);
    }
}
