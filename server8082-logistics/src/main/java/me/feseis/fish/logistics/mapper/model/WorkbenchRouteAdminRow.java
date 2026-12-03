package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 管理端路由规则列表行：带当前网点与下一跳线路编码。
 */
@Data
public class WorkbenchRouteAdminRow {
    private String routeId;
    private String currentSiteId;
    private String siteCode;
    private String siteName;
    private String destAdcodePrefix;
    private String lineId;
    private String lineCode;
    private Integer enabled;
}
