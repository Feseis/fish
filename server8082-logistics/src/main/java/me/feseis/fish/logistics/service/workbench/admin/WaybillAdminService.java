package me.feseis.fish.logistics.service.workbench.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WaybillExceptionMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.WaybillTraceMapper;
import me.feseis.fish.logistics.mapper.WorkbenchWaybillQueryMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillExceptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.mapper.model.WaybillTraceRow;
import me.feseis.fish.logistics.mapper.model.WorkbenchWaybillRow;
import me.feseis.fish.logistics.service.ClaimService;
import me.feseis.fish.logistics.service.InsuranceService;
import me.feseis.fish.logistics.service.WaybillTraceService;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchTraceItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillDetailRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillListRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillOperationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 管理端运单监管：分页查询、详情、轨迹与解除异常。
 */
@Service
@RequiredArgsConstructor
public class WaybillAdminService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int OP_SYSTEM = 1;
    private static final int TRACE_EXCEPTION_RESOLVED = 13;

    private final WorkbenchWaybillQueryMapper queryMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillExceptionMapper exceptionMapper;
    private final WaybillTraceMapper traceMapper;
    private final SiteMapper siteMapper;
    private final WaybillTraceService traceService;
    private final InsuranceService insuranceService;
    private final ClaimService claimService;
    private final WaybillStateMachine stateMachine;
    private final TransactionTemplate transactionTemplate;

    public WorkbenchWaybillListRespVO list(String keyword, Integer status, Integer bizStatus,
                                           Integer payStatus, String siteCode,
                                           LocalDate from, LocalDate to, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        LocalDateTime fromTime = from == null ? null : from.atStartOfDay();
        LocalDateTime toTime = to == null ? null : to.plusDays(1).atStartOfDay();
        List<WorkbenchWaybillRow> rows = queryMapper.listWaybills(keyword, status, bizStatus,
                payStatus, siteCode, fromTime, toTime, (safePage - 1) * safeSize, safeSize);
        long total = queryMapper.countWaybills(keyword, status, bizStatus, payStatus, siteCode,
                fromTime, toTime);
        List<WorkbenchWaybillItemVO> items = rows.stream()
                .map(row -> new WorkbenchWaybillItemVO(
                        row.getWaybillId(), row.getWaybillNo(),
                        row.getSenderName(), row.getSenderPhone(),
                        row.getReceiverName(), row.getReceiverPhone(),
                        row.getReceiverCity(), row.getReceiverDistrict(),
                        row.getStatus(), row.getBizStatus(), row.getExceptionStatus(), row.getPayStatus(),
                        row.getCurrentSiteCode(), row.getCurrentSiteName(),
                        row.getTotalAmount(), row.getCreatedAt()))
                .toList();
        return new WorkbenchWaybillListRespVO(items, total, safePage, safeSize);
    }

    public WorkbenchWaybillDetailRespVO detail(String waybillId) {
        WaybillRow row = waybillMapper.findById(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运单不存在"));
        SiteOptionRow site = row.getCurrentSiteId() == null ? null
                : siteMapper.findById(row.getCurrentSiteId()).orElse(null);
        return new WorkbenchWaybillDetailRespVO(
                row.getWaybillId(), row.getWaybillNo(),
                row.getPickupCode(), row.getReceiverCode(),
                row.getStatus(), row.getBizStatus(), row.getExceptionStatus(), row.getRouteDirection(),
                row.getPayStatus(),
                row.getSenderName(), row.getSenderPhone(),
                row.getSenderProvince(), row.getSenderCity(), row.getSenderDistrict(),
                row.getSenderDetailAddr(), row.getSenderPoiName(),
                row.getReceiverName(), row.getReceiverPhone(),
                row.getReceiverProvince(), row.getReceiverCity(), row.getReceiverDistrict(),
                row.getReceiverDetailAddr(), row.getReceiverPoiName(),
                row.getItemName(), row.getItemCategoryId(), row.getItemWeight(),
                insuranceService.findByWaybillId(waybillId).orElse(null),
                claimService.latestByWaybillId(waybillId),
                row.getFreightAmount(), row.getTotalAmount(),
                row.getPayMethod(), row.getRemark(),
                site == null ? null : site.getSiteCode(), site == null ? null : site.getSiteName(),
                row.getPickedAt(), row.getDeliveredAt(),
                row.getSignType(), row.getSignName(), row.getSignPhone(),
                row.getCreatedAt());
    }

    public List<WorkbenchTraceItemVO> trace(String waybillId) {
        if (waybillMapper.findById(waybillId).isEmpty()) {
            throw BizException.of(ErrorCode.NOT_FOUND, "运单不存在");
        }
        return traceMapper.listByWaybillId(waybillId).stream()
                .map(this::toTraceItem)
                .toList();
    }

    public WorkbenchWaybillOperationVO resolveException(String waybillId, String operatorName) {
        String name = operatorName == null || operatorName.isBlank() ? "管理员" : operatorName;
        return transactionTemplate.execute(tx -> {
            WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运单不存在"));
            if (locked.getExceptionStatus() == null || locked.getExceptionStatus() != 1) {
                throw BizException.of(ErrorCode.INVALID_PARAM, "运单当前没有异常");
            }
            WaybillExceptionRow latest = exceptionMapper.findLatestByWaybillId(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.INVALID_PARAM, "异常记录缺失，无法解除"));

            WaybillState to = stateMachine.fire(locked, WaybillEvent.EXCEPTION_RESOLVE);
            exceptionMapper.markResolved(latest.getWaybillExceptionId(), LocalDateTime.now());
            traceService.write(waybillId, OP_SYSTEM, null, name,
                    TRACE_EXCEPTION_RESOLVED, to, null, LocalDateTime.now());

            return new WorkbenchWaybillOperationVO(waybillId, locked.getWaybillNo(),
                    to.status(), to.bizStatus(), to.exceptionStatus());
        });
    }

    private WorkbenchTraceItemVO toTraceItem(WaybillTraceRow row) {
        return new WorkbenchTraceItemVO(
                row.getWaybillTraceId(), row.getTraceActionId(), row.getActionName(),
                row.getStatusAfter(), row.getBizStatusAfter(),
                row.getOperatorType(), row.getOperatorName(),
                row.getOccurredAt(), row.getSiteCode(), row.getSiteName());
    }
}
