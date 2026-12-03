package com.feseis.fish.account;

import android.content.Context;

import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.api.StaffRoleSync;
import com.feseis.fish.logistics.store.ShipmentDraftStore;

/**
 * 账号会话的唯一入口：普通登录、添加账号、切换账号都在这里完成。
 * UI 只负责展示结果，不再各自复制 SessionStore / AccountStore 的调用顺序。
 */
public final class AccountSessionManager {

    /** access 有效期 24h，切换判定留 1 小时余量。 */
    private static final long ACCESS_FRESH_MS = 23L * 60 * 60 * 1000;

    public enum Result {
        OK,
        EXPIRED,
        NETWORK
    }

    public interface Callback {
        void onResult(Result result);
    }

    private AccountSessionManager() {
    }

    /** 普通登录/注册成功：成为当前账号。 */
    public static void applyLogin(Context context, LoginResult login, String loginPhone) {
        AccountStore.setLoginPhone(login.getAccountId(), loginPhone);
        SessionStore.get().save(login);
        AccountStore.activate(login.getAccountId());
        StaffRoleSync.refresh(context, login.getAccountId(), login.getAccessToken());
    }

    /** 添加账号成功：入账号列表并直接切换为当前账号。 */
    public static void applyAddAccount(Context context, LoginResult login, String loginPhone) {
        AccountStore.setLoginPhone(login.getAccountId(), loginPhone);
        activate(context, login.getAccountId());
    }

    /**
     * 切换账号：access 新鲜直接用；否则按该账号 refresh 续期。
     * 过期/冻结/注销返回 EXPIRED，网络失败返回 NETWORK，成功返回 OK。
     */
    public static void switchTo(Context context, AccountStore.Account account,
                                Callback callback) {
        if (account == null || account.isExpired()) {
            callback.onResult(Result.EXPIRED);
            return;
        }
        LoginResult current = SessionStore.get().getSession();
        if (current != null && account.getAccountId().equals(current.getAccountId())) {
            callback.onResult(Result.OK);
            return;
        }
        if (isAccessFresh(account)) {
            activate(context, account.getAccountId());
            callback.onResult(Result.OK);
            return;
        }
        TokenRefresher.refreshFor(account.getRefreshToken(), account.getAccessToken(),
                (result, reason, accessToken, accessExpiresAt, refreshToken) -> {
                    if (result == TokenRefresher.RESULT_OK) {
                        AccountStore.updateTokens(account.getAccountId(),
                                accessToken, accessExpiresAt);
                        // 轮换制：只更新被切换账号的 refresh
                        AccountStore.updateRefreshToken(account.getAccountId(), refreshToken);
                        activate(context, account.getAccountId());
                        callback.onResult(Result.OK);
                    } else if (result == TokenRefresher.RESULT_EXPIRED) {
                        AccountStore.markExpired(account.getAccountId(), reason);
                        callback.onResult(Result.EXPIRED);
                    } else {
                        callback.onResult(Result.NETWORK);
                    }
                });
    }

    private static boolean isAccessFresh(AccountStore.Account account) {
        return account.getAccessToken() != null && !account.getAccessToken().isEmpty()
                && System.currentTimeMillis() - account.getUpdatedAt() < ACCESS_FRESH_MS;
    }

    /** 激活目标账号：先同步当前会话，再落盘单账号镜像与首页草稿清理。 */
    private static void activate(Context context, String accountId) {
        LoginResult current = SessionStore.get().getSession();
        if (current != null) {
            AccountStore.syncFromSession(current);
        }
        AccountStore.Account target = AccountStore.find(accountId);
        if (target == null) {
            return;
        }
        AccountStore.activate(accountId);
        TokenRefresher.resetReuseWindow();
        SessionStore.get().save(new LoginResult(target.getAccountId(), target.getPhone(),
                target.getRoles(), target.getAccessToken(), target.getAccessExpiresAt()));
        ShipmentDraftStore.get().clear();
        StaffRoleSync.refresh(context, accountId, target.getAccessToken());
    }
}
