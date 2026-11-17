package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

/**
 * 网点工作台批量建单结果：每条线路独立返回成功或失败。
 */
public record SiteHandoverCreateRespVO(
        String siteCode,
        List<Result> results
) {

    public record Result(
            String transportLineId,
            String lineCode,
            String handoverId,
            String handoverNo,
            Integer waybillCount,
            boolean success,
            String message
    ) {
    }
}
