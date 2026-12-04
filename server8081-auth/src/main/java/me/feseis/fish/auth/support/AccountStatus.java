package me.feseis.fish.auth.support;

/**
 * auth_account.status 词表：1 正常 / 2 冻结 / 3 注销。
 */
public final class AccountStatus {

    public static final int NORMAL = 1;
    public static final int FROZEN = 2;
    public static final int CLOSED = 3;

    private AccountStatus() {
    }
}
