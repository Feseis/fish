package me.feseis.fish.logistics.controller.workbench;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.service.DemoLocationService;
import me.feseis.fish.logistics.service.StaffTrainingService;
import me.feseis.fish.logistics.service.WaybillInboundService;
import me.feseis.fish.logistics.service.workbench.DemoBatchOrderService;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.vo.demo.BatchOrderRespVO;
import me.feseis.fish.logistics.vo.demo.DemoLocationResetRespVO;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueReqVO;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillSiteRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端系统工具：复用入站、发证与复位服务，把入口从内部接口挪到鉴权前缀下并补审计。
 */
@RestController
@RequestMapping("/logistics/workbench/tools")
@RequiredArgsConstructor
public class WorkbenchToolsController {

    private final WaybillInboundService waybillInboundService;
    private final StaffTrainingService staffTrainingService;
    private final DemoLocationService demoLocationService;
    private final DemoBatchOrderService demoBatchOrderService;
    private final WorkbenchAuditService auditService;
    private final WaybillMapper waybillMapper;

    @GetMapping("/waybill-site")
    public WaybillSiteRespVO waybillSite(@RequestParam String waybillNo) {
        return waybillInboundService.locate(waybillNo);
    }

    @PostMapping("/inbound")
    public InboundResp inbound(
            @Valid @RequestBody InboundReq req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WaybillSiteRespVO site = waybillInboundService.locate(req.waybillNo());
        if (site.siteCode() == null || site.siteCode().isBlank()) {
            return new InboundResp(null, null, site.status(), site.statusName(),
                    site.handlerPhone(), List.of(), List.of());
        }
        WaybillInboundRespVO result = waybillInboundService.inbound(new WaybillInboundReqVO(
                site.siteCode(), LocalDateTime.now(), List.of(req.waybillNo())));
        auditService.record(phone, name, "TOOL_INBOUND", "WAYBILL", req.waybillNo(),
                "网点 " + site.siteCode() + "，接受 " + result.accepted().size()
                        + " 票，拒绝 " + result.rejected().size() + " 票");
        return new InboundResp(site.siteCode(), site.siteName(), site.status(), site.statusName(),
                site.handlerPhone(), result.accepted(), result.rejected());
    }

    @PostMapping("/training-voucher")
    public StaffTrainingIssueRespVO trainingVoucher(
            @Valid @RequestBody VoucherReq req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        StaffTrainingIssueRespVO result = staffTrainingService.issue(
                new StaffTrainingIssueReqVO(req.phone(), req.staffRole(), req.siteNo()));
        auditService.record(phone, name, "TOOL_VOUCHER", "STAFF", req.phone(),
                "网点 " + req.siteNo() + "，凭证 " + result.voucherCode());
        return result;
    }

    @PostMapping("/reset-locations")
    public DemoLocationResetRespVO resetLocations(
            @RequestParam(defaultValue = "true") boolean dryRun,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        DemoLocationResetRespVO result = demoLocationService.reset(dryRun);
        if (!dryRun) {
            auditService.record(phone, name, "TOOL_RESET", "LOCATION", null,
                    "复位司机 " + result.driverResetCount() + " 名，车辆 "
                            + result.vehicleResetCount() + " 辆");
        }
        return result;
    }

    @PostMapping("/batch-orders")
    public BatchOrderRespVO batchOrders(
            @Valid @RequestBody BatchOrderReq req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        BatchOrderRespVO result = demoBatchOrderService.batchCreate(
                accountId, phone, name, req.count(), req.route());
        String range = result.items().isEmpty() ? ""
                : "，运单 " + result.items().get(0).waybillNo() + " ~ "
                        + result.items().get(result.items().size() - 1).waybillNo();
        auditService.record(phone, name, "TOOL_BATCH_ORDER", "WAYBILL", null,
                DemoBatchOrderService.describeRoute(req.route()) + " 批量下单 " + req.count()
                        + " 单，成功 " + result.successCount()
                        + "，失败 " + result.failures().size() + range);
        return result;
    }

    /** 演示排障：清空收件码错误次数与 30 分钟锁定，不改变运单状态。 */
    @PostMapping("/receiver-code/reset")
    public ReceiverCodeResetResp resetReceiverCode(
            @Valid @RequestBody ReceiverCodeResetReq req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        WaybillRow waybill = waybillMapper.findByNo(req.waybillNo())
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        if (!Integer.valueOf(1).equals(waybill.getPayMethod())
                || waybill.getReceiverCode() == null || waybill.getReceiverCode().isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "该运单不是寄付单或没有收件码");
        }
        waybillMapper.resetReceiverCodeFail(waybill.getWaybillId());
        auditService.record(phone, name, "TOOL_RECEIVER_CODE_RESET", "WAYBILL",
                waybill.getWaybillNo(), "重置收件码错误次数与锁定");
        return new ReceiverCodeResetResp(waybill.getWaybillNo(), waybill.getReceiverCode(),
                "已重置收件码错误次数与锁定");
    }

    public record InboundReq(@NotBlank(message = "运单号不能为空") String waybillNo) {
    }

    public record ReceiverCodeResetReq(@NotBlank(message = "运单号不能为空") String waybillNo) {
    }

    public record ReceiverCodeResetResp(String waybillNo, String receiverCode, String message) {
    }

    public record BatchOrderReq(
            @NotNull(message = "下单数量不能为空")
            @Min(value = 1, message = "下单数量至少 1 单")
            @Max(value = 30, message = "单次最多 30 单")
            Integer count,

            /** 演示路线：LINPING 临平线（默认），XIHU 西湖线。 */
            String route
    ) {
    }

    public record VoucherReq(
            @NotBlank(message = "手机号不能为空")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
            String phone,
            @NotNull(message = "岗位不能为空")
            @Min(value = 1, message = "岗位不合法")
            @Max(value = 3, message = "岗位不合法")
            Integer staffRole,
            @NotBlank(message = "网点编码不能为空")
            String siteNo
    ) {
    }

    public record InboundResp(
            String siteCode,
            String siteName,
            Integer status,
            String statusName,
            String handlerPhone,
            List<WaybillInboundRespVO.Accepted> accepted,
            List<WaybillInboundRespVO.Rejected> rejected
    ) {
    }
}
