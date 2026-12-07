package me.feseis.fish.logistics.vo.workbench;

/**
 * 网点在职快递员候选，供派送任务规划使用。
 */
public record DeliveryCourierVO(
        String staffId,
        String staffNo,
        String staffName,
        String staffPhone
) {
}
