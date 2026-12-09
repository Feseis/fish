package com.feseis.fish.logistics.api;

import android.content.Context;

import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;

/**
 * 登录、注册、切号成功后主动刷新物流岗位缓存。
 * 后台授予物流员工角色后也能自愈，不必强制重新登录。
 */
public final class StaffRoleSync {

    private StaffRoleSync() {
    }

    public static void refresh(Context context, String accountId, String accessToken) {
        refresh(context, accountId, accessToken, null);
    }

    /** 回调在主线程；查询失败保持原缓存，不影响登录或切号。 */
    public static void refresh(Context context, String accountId, String accessToken,
                               Runnable onFinished) {
        AccountStore.Account account = AccountStore.find(accountId);
        if (account == null) {
            finish(onFinished);
            return;
        }
        String token = accessToken == null || accessToken.isEmpty()
                ? account.getAccessToken() : accessToken;
        if (token == null || token.isEmpty()) {
            finish(onFinished);
            return;
        }
        LogisticsApiProvider.get(context).getStaffMe(token, result -> {
            if (result.isSuccess() && result.getData() != null) {
                AccountStore.updateStaffRole(accountId, result.getData().getStaffRole());
                AccountStore.updateSiteName(accountId, result.getData().getSiteName());
                AccountStore.addRole(accountId, 2);
                LoginResult session = SessionStore.get().getSession();
                if (session != null && accountId.equals(session.getAccountId())) {
                    SessionStore.get().addRole(2);
                }
            }
            finish(onFinished);
        });
    }

    private static void finish(Runnable onFinished) {
        if (onFinished != null) {
            onFinished.run();
        }
    }
}
