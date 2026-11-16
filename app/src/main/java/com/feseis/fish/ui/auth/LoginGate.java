package com.feseis.fish.ui.auth;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.fragment.app.Fragment;

import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.ui.settings.ConnectServiceActivity;

/**
 * 需要账号 ID 的动作统一从这里进入：
 * 已配置服务地址 → 登录页；未配置 → 先连接服务。
 */
public final class LoginGate {

    private LoginGate() {
    }

    public static boolean isLoggedIn() {
        return SessionStore.get().isLoggedIn();
    }

    public static void start(Activity activity) {
        activity.startActivity(intent(activity));
    }

    public static void start(Fragment fragment) {
        fragment.startActivity(intent(fragment.requireContext()));
    }

    private static Intent intent(Context context) {
        if (AuthEndpoint.get(context).isEmpty()) {
            return new Intent(context, ConnectServiceActivity.class);
        }
        return new Intent(context, LoginActivity.class);
    }
}
