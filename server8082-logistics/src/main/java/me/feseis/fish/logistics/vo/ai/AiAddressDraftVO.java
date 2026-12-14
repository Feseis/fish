package me.feseis.fish.logistics.vo.ai;

import me.feseis.fish.logistics.vo.address.PoiVO;

/**
 * 单侧地址草稿。poi 为高德接口验证过的候选点；addressText 是用户原话，用于展示与追问。
 */
public record AiAddressDraftVO(
        String contactName,
        String contactPhone,
        String addressText,
        PoiVO poi
) {
}
