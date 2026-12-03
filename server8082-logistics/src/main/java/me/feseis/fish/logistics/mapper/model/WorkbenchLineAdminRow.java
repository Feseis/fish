package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 管理端运输线路列表行：带起终点网点编码与名称。
 */
@Data
public class WorkbenchLineAdminRow {
    private String lineId;
    private String lineCode;
    private String originSiteId;
    private String originSiteCode;
    private String originSiteName;
    private String destSiteId;
    private String destSiteCode;
    private String destSiteName;
    private Integer lineType;
    private Integer transitHours;
    private Integer enabled;
}
