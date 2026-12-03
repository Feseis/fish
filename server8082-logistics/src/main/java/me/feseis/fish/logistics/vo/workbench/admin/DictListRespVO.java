package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 字典列表响应，沿用统一分页结构；字典不分页，page 固定 1。
 */
public record DictListRespVO(
        List<DictItemVO> items,
        long total,
        int page,
        int size
) {
}
