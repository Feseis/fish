package me.feseis.fish.auth.api.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内部账号管理列表项：工作台只读账号总览，不承载密码与登录明细。
 */
public record AccountAdminItemDTO(
        String accountId,
        String phone,
        Integer status,
        String realName,
        List<String> roles,
        LocalDateTime createdAt
) {
}
