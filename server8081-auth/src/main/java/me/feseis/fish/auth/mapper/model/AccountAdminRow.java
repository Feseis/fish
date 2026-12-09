package me.feseis.fish.auth.mapper.model;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 账号管理列表行：账号 + 资料姓名 + 角色名。
 */
@Data
public class AccountAdminRow {
    private String accountId;
    private String phone;
    private Integer status;
    private String realName;
    private String roleNames;
    private LocalDateTime createdAt;
}
