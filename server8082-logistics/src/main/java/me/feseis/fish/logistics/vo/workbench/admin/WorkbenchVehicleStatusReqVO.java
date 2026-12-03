package me.feseis.fish.logistics.vo.workbench.admin;

/**
 * 车辆状态切换入参。1可用 2维修 3停用。
 */
public record WorkbenchVehicleStatusReqVO(Integer status) {
}
