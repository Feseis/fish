package me.feseis.fish.logistics.config.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 工作台管理员配置。平台级管理员由手机号白名单判定，不新增员工角色。
 */
@ConfigurationProperties(prefix = "logistics.workbench")
public record WorkbenchProperties(
        List<String> adminPhones,
        boolean cookieSecure,
        int pendingTimeoutHours
) {

    public WorkbenchProperties {
        adminPhones = adminPhones == null
                ? List.of()
                : adminPhones.stream()
                        .map(WorkbenchProperties::normalize)
                        .filter(phone -> !phone.isBlank())
                        .toList();
        if (pendingTimeoutHours <= 0) {
            pendingTimeoutHours = 2;
        }
    }

    public boolean isAdmin(String phone) {
        return adminPhones.contains(normalize(phone));
    }

    public static String normalize(String phone) {
        if (phone == null) {
            return "";
        }
        String digits = phone.replaceAll("\\D", "");
        return digits.startsWith("86") && digits.length() == 13 ? digits.substring(2) : digits;
    }
}
