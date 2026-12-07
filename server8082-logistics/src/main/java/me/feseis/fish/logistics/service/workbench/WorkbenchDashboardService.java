package me.feseis.fish.logistics.service.workbench;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WorkbenchQueryMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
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
    private final SiteMapper siteMapper;

    public WorkbenchDashboardRespVO load(String siteCode) {
        LocalDate today = LocalDate.now();
        var from = today.atStartOfDay();
        String normalizedSiteCode = normalizeSiteCode(siteCode);
        String siteId = resolveSiteId(normalizedSiteCode);
        WorkbenchDashboardRespVO.Metrics metrics = new WorkbenchDashboardRespVO.Metrics(
                queryMapper.countTrace(TRACE_ACTION_ARRIVE, from, siteId),
                queryMapper.countDeparted(from, siteId),
                queryMapper.countHandoverByStatus(STATUS_PENDING, siteId),
                queryMapper.countHandoverByStatus(STATUS_TRANSIT, siteId),
                queryMapper.countStored(siteId),
                queryMapper.countDelivery(siteId),
                queryMapper.countReturnSign(siteId),
                queryMapper.countException(siteId),
                queryMapper.countClaimPending(siteId),
                queryMapper.countClaimWaitPayout(siteId),
                queryMapper.sumClaimPaid(siteId),
                queryMapper.countActiveInsurance(siteId),
                queryMapper.countPendingHandoverWaybills(siteId),
                queryMapper.countSealedHandoverWaybills(siteId));
        List<WorkbenchDashboardRespVO.SiteSummary> sites = queryMapper.listSiteSummaries().stream()
                .map(row -> new WorkbenchDashboardRespVO.SiteSummary(
                        row.getSiteCode(), row.getSiteName(),
                        intValue(row.getStoredCount()), intValue(row.getDeliveryCount()),
                        intValue(row.getReturnSignCount()),
                        intValue(row.getPendingHandoverCount()),
                        intValue(row.getTransitHandoverCount()),
                        intValue(row.getPendingCount()),
                        intValue(row.getSealedCount())))
                .toList();
        var recent = handoverService.list(normalizedSiteCode, null, null, null, null, null, 1, 10).items();
        return new WorkbenchDashboardRespVO(today.toString(), metrics, sites, recent);
    }

    private String resolveSiteId(String siteCode) {
        if (siteCode == null) {
            return null;
        }
        SiteOptionRow site = siteMapper.findByCode(siteCode)
                .filter(row -> Integer.valueOf(1).equals(row.getEnabled()))
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "网点不存在或已停用"));
        return site.getSiteId();
    }

    private static String normalizeSiteCode(String siteCode) {
        if (siteCode == null) {
            return null;
        }
        String trimmed = siteCode.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }
}
