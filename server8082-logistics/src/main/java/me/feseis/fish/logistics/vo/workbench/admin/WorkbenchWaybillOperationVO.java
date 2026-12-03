package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 管理端运单状态变更结果。
 */
public record WorkbenchWaybillOperationVO(
        String waybillId,
        String waybillNo,
        Integer status,
        Integer bizStatus,
        Integer exceptionStatus
) {
}
