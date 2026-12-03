package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 新增/编辑运输线路入参。
 */
public record WorkbenchLineSaveReqVO(
        String lineCode,
        String originSiteId,
        String destSiteId,
        Integer lineType,
        Integer transitHours
) {
}
