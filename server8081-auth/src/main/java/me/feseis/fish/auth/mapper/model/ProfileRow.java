package me.feseis.fish.auth.mapper.model;

import java.time.LocalDate;

import lombok.Data;

/**
 * 账号 + 用户资料联表行；资料行缺失时后半部分为 NULL。
 */
@Data
public class ProfileRow {
    private String accountId;
    private String phone;
    private String realName;
    private String nickname;
    private String avatarUrl;
    private Integer gender;
    private LocalDate birthday;
    private String email;
}
