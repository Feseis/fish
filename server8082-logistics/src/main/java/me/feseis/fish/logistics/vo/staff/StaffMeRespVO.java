package me.feseis.fish.logistics.vo.staff;

/**
 * 当前账号的在职员工信息，供 App 判断是否显示物流入口与工作台。
 */
public record StaffMeRespVO(
        String staffId,
        String staffNo,
        String staffName,
        Integer staffRole,
        String siteId,
        String siteCode,
        String siteName,
        Integer siteType
) {
}
