package me.feseis.fish.logistics.vo.ai;

/**
 * 用户点选候选后的提交。field 取 sender / receiver / category，二选一填写 poiId 或 categoryId。
 */
public record AiSelectionVO(String field, String poiId, Integer categoryId) {
}
