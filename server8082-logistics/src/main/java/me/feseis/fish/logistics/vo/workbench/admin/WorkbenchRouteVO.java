package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 管理端路由规则列表项。
 */
public record WorkbenchRouteVO(
        String routeId,
        String currentSiteId,
        String siteCode,
        String siteName,
        String destAdcodePrefix,
        String lineId,
        String lineCode,
        Integer enabled
) {
}
