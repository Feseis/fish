package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 交接单分页列表。
 */
public record WorkbenchHandoverListRespVO(
        List<WorkbenchHandoverItemVO> items,
        long total,
        int page,
        int size
) {
}
