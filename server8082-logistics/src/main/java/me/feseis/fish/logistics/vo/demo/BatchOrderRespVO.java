package me.feseis.fish.logistics.vo.demo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 工作台批量下单并模拟支付结果；单笔失败不影响后续，成功与失败分别返回。
 */
public record BatchOrderRespVO(
        int requested,
        int successCount,
        List<Item> items,
        List<Failure> failures
) {

    public record Item(
            int index,
            String waybillId,
            String waybillNo,
            String paymentNo,
            BigDecimal amount,
            Integer payStatus
    ) {
    }

    public record Failure(
            int index,
            String waybillNo,
            String stage,
            String message
    ) {
    }
}
