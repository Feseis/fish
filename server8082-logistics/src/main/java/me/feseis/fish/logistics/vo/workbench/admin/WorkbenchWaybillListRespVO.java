package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 运单监管分页列表。
 */
public record WorkbenchWaybillListRespVO(
        List<WorkbenchWaybillItemVO> items,
        long total,
        int page,
        int size
) {
}
