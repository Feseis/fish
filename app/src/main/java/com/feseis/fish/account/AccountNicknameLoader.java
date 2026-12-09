package com.feseis.fish.account;

import android.content.Context;

import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.logistics.api.StaffRoleSync;

import java.util.HashSet;
import java.util.Set;

/**
 * 按各账号本地 access 刷新昵称与员工网点缓存；同一实例内每个账号只请求一次。
 * 登录页与账号中心共用，避免两处各写一套逐账号拉取逻辑。
 */
public final class AccountNicknameLoader {

    private final Set<String> requested = new HashSet<>();
    private final Set<String> staffRequested = new HashSet<>();

    /** 回调在主线程；昵称或网点更新后触发，调用方需自行判断页面是否存活。 */
    public void load(Context context, Runnable onChanged) {
        Context appContext = context.getApplicationContext();
        for (AccountStore.Account account : AccountStore.list()) {
            if (account.isExpired()) {
                continue;
            }
            String token = account.getAccessToken();
            if (token == null || token.isEmpty()) {
                continue;
            }
            String accountId = account.getAccountId();
            if (!this.requested.add(accountId)) {
                continue;
            }
            AuthApiProvider.get().getProfile(token, result -> {
                if (!result.isSuccess() || result.getData() == null) {
                    return;
                }
                String value = result.getData().getNickname();
                if (value == null || value.isEmpty()) {
                    return;
                }
                AccountStore.updateNickname(accountId, value);
                onChanged.run();
            });
            if (account.getRoles().contains(2) && this.staffRequested.add(accountId)) {
                StaffRoleSync.refresh(appContext, accountId, token, onChanged);
            }
        }
    }
}
