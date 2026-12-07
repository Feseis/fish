package me.feseis.fish.logistics.vo.staff;

import java.util.List;

/**
 * 一键揽收结果：按票返回成功与失败明细，单票失败不影响其余票。
 */
public record BatchPickupRespVO(
        String siteCode,
        String siteName,
        int pickedCount,
        int failedCount,
        List<Item> picked,
        List<Failure> failures
) {

    public BatchPickupRespVO {
        picked = picked == null ? List.of() : List.copyOf(picked);
        failures = failures == null ? List.of() : List.copyOf(failures);
    }

    public record Item(
            String waybillId,
            String waybillNo,
            Integer status
    ) {
    }

    public record Failure(
            String waybillNo,
            String message
    ) {
    }
}
