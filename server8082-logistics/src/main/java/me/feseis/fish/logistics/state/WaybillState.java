package me.feseis.fish.logistics.state;

import me.feseis.fish.logistics.mapper.model.WaybillRow;

/**
 * 运单四维状态快照（D-106）。transport 只表示运输阶段，取消/异常/退回各占一维。
 *
 * @param status          1待揽收 2已揽收 3运输中 10已入站 4派送中 5已签收
 * @param bizStatus       0正常 1已取消 2退回中 3已退回
 * @param exceptionStatus 0正常 1异常
 * @param routeDirection  1正向 2退回
 */
public record WaybillState(int status, int bizStatus, int exceptionStatus, int routeDirection) {

    public static WaybillState of(WaybillRow row) {
        return new WaybillState(
                row.getStatus() == null ? 1 : row.getStatus(),
                row.getBizStatus() == null ? 0 : row.getBizStatus(),
                row.getExceptionStatus() == null ? 0 : row.getExceptionStatus(),
                row.getRouteDirection() == null ? 1 : row.getRouteDirection());
    }
}
