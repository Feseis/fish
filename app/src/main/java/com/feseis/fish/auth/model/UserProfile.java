package com.feseis.fish.auth.model;

/**
 * 对应后端 ProfileRespVO；手机号已脱敏，未填写字段为空串或 0。
 */
public final class UserProfile {

    private final String accountId;
    private final String phone;
    private final String realName;
    private final String nickname;
    private final String avatarUrl;
    private final int gender;
    private final String birthday;
    private final String email;

    public UserProfile(String accountId, String phone, String realName, String nickname,
                       String avatarUrl, int gender, String birthday, String email) {
        this.accountId = accountId;
        this.phone = phone;
        this.realName = realName;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.gender = gender;
        this.birthday = birthday;
        this.email = email;
    }

    public String getAccountId() {
        return this.accountId;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getRealName() {
        return this.realName;
    }

    public String getNickname() {
        return this.nickname;
    }

    public String getAvatarUrl() {
        return this.avatarUrl;
    }

    /** 1男 2女；0 表示未填写。 */
    public int getGender() {
        return this.gender;
    }

    public String getBirthday() {
        return this.birthday;
    }

    public String getEmail() {
        return this.email;
    }
}
