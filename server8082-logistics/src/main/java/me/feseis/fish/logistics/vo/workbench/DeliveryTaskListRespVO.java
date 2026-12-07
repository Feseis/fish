package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

/**
 * 工作台派送任务分页列表。
 */
public record DeliveryTaskListRespVO(
        List<DeliveryTaskVO> items,
        long total,
        int page,
        int size
) {
}
