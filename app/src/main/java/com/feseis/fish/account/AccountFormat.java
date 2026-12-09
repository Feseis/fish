package com.feseis.fish.account;

import android.content.Context;

import com.feseis.fish.R;
import com.feseis.fish.auth.store.AccountStore;

/**
 * 账号展示规则的唯一实现：昵称、岗位、头像文字、手机号脱敏。
 * 登录页、账号中心、账号列表与「我的」页都从这里取文案，避免各写一套。
 */
public final class AccountFormat {

    private AccountFormat() {
    }

    /** 有昵称用昵称；没有昵称用「飞鱼用户 + 手机号后两位」。 */
    public static String displayName(Context context, AccountStore.Account account) {
        if (account != null) {
            String nickname = account.getNickname();
            if (nickname != null && !nickname.isEmpty()) {
                return nickname;
            }
            String phone = account.getPhone();
            String suffix = phone != null && phone.length() >= 2
                    ? phone.substring(phone.length() - 2) : "";
            return context.getString(R.string.profile_default_name) + suffix;
        }
        return context.getString(R.string.profile_default_name);
    }

    /** auth 角色不含物流员工显示普通；含 2 时按本地缓存的具体岗位显示。 */
    public static String occupationLabel(Context context, AccountStore.Account account) {
        if (account == null || !account.getRoles().contains(2)) {
            return context.getString(R.string.occupation_normal);
        }
        switch (account.getStaffRole()) {
            case 1:
                return context.getString(R.string.occupation_courier);
            case 2:
                return context.getString(R.string.occupation_service);
            case 3:
                return context.getString(R.string.occupation_driver);
            default:
                return context.getString(R.string.occupation_staff);
        }
    }

    /** 没有头像上传能力，用手机号后两位作为头像文字。 */
    public static String avatarLabel(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "鱼";
        }
        return phone.length() >= 2 ? phone.substring(phone.length() - 2) : phone;
    }

    /** 11 位手机号隐藏中间 4 位；后端已脱敏的值原样返回。 */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone == null ? "" : phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /** 手机号与岗位拼接；手机号为空时只显示岗位，避免出现前导分隔符。 */
    public static String withOccupation(String phone, String occupation) {
        if (phone == null || phone.isEmpty()) {
            return occupation;
        }
        return phone + " · " + occupation;
    }

    /** 账号副行：手机号 · 网点 · 身份；空值自动跳过。 */
    public static String detailLine(Context context, AccountStore.Account account) {
        if (account == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        appendPart(builder, account.getPhone());
        if (account.getRoles().contains(2)) {
            appendPart(builder, account.getSiteName());
        }
        appendPart(builder, occupationLabel(context, account));
        return builder.toString();
    }

    private static void appendPart(StringBuilder builder, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(" · ");
        }
        builder.append(value);
    }
}
