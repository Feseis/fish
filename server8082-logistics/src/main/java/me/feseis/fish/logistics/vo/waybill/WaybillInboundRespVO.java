package me.feseis.fish.logistics.vo.waybill;

import java.util.List;

/**
 * 网点机器入站结果：按票返回接受与拒绝明细，单票失败不影响其他票。
 */
public record WaybillInboundRespVO(
        String siteCode,
        List<Accepted> accepted,
        List<Rejected> rejected
) {

    public record Accepted(
            String waybillNo,
            String waybillId,
            Integer status,
            Integer bizStatus,
            boolean already
    ) {
    }

    public record Rejected(
            String waybillNo,
            String code,
            String message
    ) {
    }
}
