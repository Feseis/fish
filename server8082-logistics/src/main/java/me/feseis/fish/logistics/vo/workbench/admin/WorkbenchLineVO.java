package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 管理端运输线路列表项。
 */
public record WorkbenchLineVO(
        String lineId,
        String lineCode,
        String originSiteId,
        String originSiteCode,
        String originSiteName,
        String destSiteId,
        String destSiteCode,
        String destSiteName,
        Integer lineType,
        Integer transitHours,
        Integer enabled
) {
}
