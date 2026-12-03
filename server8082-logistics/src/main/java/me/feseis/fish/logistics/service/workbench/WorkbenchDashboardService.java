package me.feseis.fish.logistics.service.workbench;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.WorkbenchQueryMapper;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchDashboardRespVO;
import org.springframework.stereotype.Service;

/**
 * 概览指标。口径与各网点工作台列表保持一致。
 */
@Service
@RequiredArgsConstructor
public class WorkbenchDashboardService {

    private static final int TRACE_ACTION_ARRIVE = 2;
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_TRANSIT = 1;

    private final WorkbenchQueryMapper queryMapper;
    private final WorkbenchHandoverService handoverService;

    public WorkbenchDashboardRespVO load() {
        LocalDate today = LocalDate.now();
        var from = today.atStartOfDay();
        WorkbenchDashboardRespVO.Metrics metrics = new WorkbenchDashboardRespVO.Metrics(
                queryMapper.countTrace(TRACE_ACTION_ARRIVE, from),
                queryMapper.countDeparted(from),
                queryMapper.countHandoverByStatus(STATUS_PENDING),
                queryMapper.countHandoverByStatus(STATUS_TRANSIT),
                queryMapper.countStored(),
                queryMapper.countDelivery(),
                queryMapper.countReturnSign(),
                queryMapper.countException(),
                queryMapper.countClaimPending(),
                queryMapper.countClaimWaitPayout(),
                queryMapper.sumClaimPaid(),
                queryMapper.countActiveInsurance());
        List<WorkbenchDashboardRespVO.SiteSummary> sites = queryMapper.listSiteSummaries().stream()
                .map(row -> new WorkbenchDashboardRespVO.SiteSummary(
                        row.getSiteCode(), row.getSiteName(),
                        intValue(row.getStoredCount()), intValue(row.getDeliveryCount()),
                        intValue(row.getReturnSignCount()),
                        intValue(row.getPendingHandoverCount()),
                        intValue(row.getTransitHandoverCount())))
                .toList();
        var recent = handoverService.list(null, null, null, null, null, null, 1, 10).items();
        return new WorkbenchDashboardRespVO(today.toString(), metrics, sites, recent);
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }
}
