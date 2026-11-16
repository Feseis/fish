package com.feseis.fish.logistics.api;

import android.content.Context;

import com.feseis.fish.auth.store.AccountStore;

/**
 * 登录、注册、切号成功后主动刷新物流岗位缓存。
 * 账号切换页只读缓存，非物流账号直接跳过，不发请求。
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
        if (account == null || !account.getRoles().contains(2)) {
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
