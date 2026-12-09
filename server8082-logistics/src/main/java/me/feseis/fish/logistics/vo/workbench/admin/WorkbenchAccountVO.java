package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端账号总览行：只读，不承载密码与登录明细。
 */
public record WorkbenchAccountVO(
        String accountId,
        String phone,
        Integer status,
        String realName,
        List<String> roles,
        LocalDateTime createdAt
) {
}
