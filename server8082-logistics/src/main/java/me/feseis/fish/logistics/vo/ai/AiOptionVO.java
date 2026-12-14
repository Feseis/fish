package me.feseis.fish.logistics.vo.ai;

/**
 * 候选选项。地址候选填 poiId，类别候选填 categoryId；label 为展示文案。
 */
public record AiOptionVO(
        String field,
        String poiId,
        Integer categoryId,
        String label,
        String address
) {
}
