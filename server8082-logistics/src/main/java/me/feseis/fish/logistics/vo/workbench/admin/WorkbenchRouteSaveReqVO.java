package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 新增/编辑路由规则入参。
 */
public record WorkbenchRouteSaveReqVO(
        String currentSiteId,
        String destAdcodePrefix,
        String transportLineId
) {
}
