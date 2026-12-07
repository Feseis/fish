package me.feseis.fish.logistics.vo.workbench.admin;

import java.math.BigDecimal;
import java.util.List;

/**
 * 工作台概览：全网指标、网点汇总与最近交接单。
 */
public record WorkbenchDashboardRespVO(
        String date,
        Metrics metrics,
        List<SiteSummary> sites,
        List<WorkbenchHandoverItemVO> recentHandovers
) {

    public record Metrics(
            long todayInbound,
            long todayDeparted,
            long pendingHandovers,
            long transitHandovers,
            long storedWaybills,
            long deliveryWaybills,
            long returnSignWaybills,
            long exceptionWaybills,
            long claimPending,
            long claimWaitPayout,
            BigDecimal claimPaidAmount,
            long activeInsurance,
            long pendingHandoverWaybills,
            long sealedHandoverWaybills
    ) {
    }

    public record SiteSummary(
            String siteCode,
            String siteName,
            int storedCount,
            int deliveryCount,
            int returnSignCount,
            int pendingHandoverCount,
            int transitHandoverCount,
            int pendingCount,
            int sealedCount
    ) {
    }
}
