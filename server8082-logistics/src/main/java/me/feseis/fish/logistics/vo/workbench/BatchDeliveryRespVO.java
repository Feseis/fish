package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

/**
 * 一键派送结果：签收成功数、失败数与失败明细。
 */
public record BatchDeliveryRespVO(
        String deliveryTaskId,
        int signed,
        int skipped,
        int failed,
        boolean completed,
        List<Failure> failures
) {

    public record Failure(String waybillNo, String message) {
    }
}
