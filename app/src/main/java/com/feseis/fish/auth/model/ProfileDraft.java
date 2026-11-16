package com.feseis.fish.auth.model;

/**
 * 账号资料编辑入参。gender 为 0 表示未填写；空字符串表示清空。
 */
public final class ProfileDraft {

    private final String realName;
    private final String nickname;
    private final int gender;
    private final String birthday;
    private final String email;

    public ProfileDraft(String realName, String nickname, int gender,
                        String birthday, String email) {
        this.realName = realName;
        this.nickname = nickname;
        this.gender = gender;
        this.birthday = birthday;
        this.email = email;
    }

    public String getRealName() {
        return this.realName;
    }

    public String getNickname() {
        return this.nickname;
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
