package com.feseis.fish.auth.store;

import com.feseis.fish.auth.model.LoginResult;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存登录态。access 令牌只放内存；refresh 令牌在真实阶段由 CookieJar 托管。
 */
public final class SessionStore {

    private static final SessionStore INSTANCE = new SessionStore();

    private LoginResult session;

    private SessionStore() {
    }

    public static SessionStore get() {
        return INSTANCE;
    }

    public synchronized void save(LoginResult result) {
        this.session = result;
    }

    public synchronized LoginResult getSession() {
        return this.session;
    }

    public synchronized boolean isLoggedIn() {
        return this.session != null;
    }

    /** 入职成功后本地补角色，避免必须重新登录才能看到员工入口。 */
    public synchronized void addRole(int role) {
        if (this.session == null || this.session.getRoles().contains(role)) {
            return;
        }
        List<Integer> roles = new ArrayList<>(this.session.getRoles());
        roles.add(role);
        this.session = new LoginResult(this.session.getAccountId(), this.session.getPhone(),
                roles, this.session.getAccessToken(), this.session.getAccessExpiresAt());
    }

    public synchronized void clear() {
        this.session = null;
    }
}
