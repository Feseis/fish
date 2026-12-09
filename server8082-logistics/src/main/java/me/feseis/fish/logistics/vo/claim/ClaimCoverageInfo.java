package me.feseis.fish.logistics.vo.claim;

import java.math.BigDecimal;
import java.util.List;

/**
 * 运单可理赔信息：只读，供详情页展示申请入口与赔付上限。
 * claimable=false 时 coverageSource 为 0、coverageLimit 为 null。
 */
public record ClaimCoverageInfo(
        boolean claimable,
        Integer coverageSource,
        BigDecimal coverageLimit,
        List<Integer> allowedClaimTypes
) {
}
