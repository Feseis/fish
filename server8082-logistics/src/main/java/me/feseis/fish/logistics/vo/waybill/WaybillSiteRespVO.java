package me.feseis.fish.logistics.vo.waybill;

/**
 * 运单当前所在网点，供网点入站脚本定位；未揽收时网点字段为空。
 */
public record WaybillSiteRespVO(
        String waybillNo,
        Integer status,
        String siteCode,
        String siteName
) {
}
