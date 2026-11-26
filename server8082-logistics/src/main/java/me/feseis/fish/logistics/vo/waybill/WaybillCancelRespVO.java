package me.feseis.fish.logistics.vo.waybill;

/**
 * 取消结果：status 为运输阶段，bizStatus 为业务分支；
 * cancelPending 为 true 表示已受理、货物到下一站入站时再生效。
 */
public record WaybillCancelRespVO(
        String waybillId,
        String waybillNo,
        Integer status,
        Integer bizStatus,
        boolean cancelPending
) {
}
