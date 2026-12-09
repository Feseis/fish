package com.feseis.fish.auth.store;

import android.content.Context;
import android.content.SharedPreferences;

import com.feseis.fish.auth.model.LoginResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 多账号本地存储：每个账号独立保存 24h access 与 7d refresh。
 * 只记录账号快照，不参与接口调用；当前账号由 active_account_id 标记。
 */
public final class AccountStore {

    public static final String REASON_EXPIRED = "TOKEN_EXPIRED";
    public static final String REASON_FROZEN = "FROZEN";
    public static final String REASON_CLOSED = "CLOSED";

    /** 旧明文文件，只在首次升级时读取一次。 */
    private static final String LEGACY_PREFS_NAME = "fish_accounts";
    private static final String PREFS_NAME = "fish_accounts_secure";
    private static final String KEY_ACCOUNTS = "accounts";
    private static final String KEY_ACTIVE = "active_account_id";

    private static SharedPreferences prefs;

    private AccountStore() {
    }

    public static void init(Context context) {
        Context app = context.getApplicationContext();
        prefs = EncryptedPrefs.open(app, PREFS_NAME);
        migrateLegacyPrefs(app.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE));
        migrateLegacySession();
    }

    /** 一次性迁移：旧明文账号列表写入加密存储，随后清空旧文件。 */
    private static void migrateLegacyPrefs(SharedPreferences legacy) {
        if (prefs == null) {
            return;
        }
        if (prefs.getString(KEY_ACCOUNTS, "").isEmpty()) {
            String accounts = legacy.getString(KEY_ACCOUNTS, "");
            if (!accounts.isEmpty()) {
                prefs.edit()
                        .putString(KEY_ACCOUNTS, accounts)
                        .putString(KEY_ACTIVE, legacy.getString(KEY_ACTIVE, ""))
                        .commit();
            }
        }
        if (!legacy.getAll().isEmpty()) {
            legacy.edit().clear().commit();
        }
    }

    /** 升级前只有单账号 refresh，首次启动时迁移成账号列表，避免切号页为空。 */
    private static synchronized void migrateLegacySession() {
        if (prefs == null || !read().isEmpty() || !PersistentSessionStore.hasSession()) {
            return;
        }
        String accountId = PersistentSessionStore.getAccountId();
        if (accountId.isEmpty()) {
            return;
        }
        Account account = new Account(accountId);
        account.phone = PersistentSessionStore.getPhone();
        account.roles = PersistentSessionStore.getRoles();
        account.refreshToken = PersistentSessionStore.getRefreshToken();
        List<Account> accounts = new ArrayList<>();
        accounts.add(account);
        write(accounts);
        prefs.edit().putString(KEY_ACTIVE, accountId).apply();
    }

    /** 登录/注册成功后写入账号；已有的账号更新令牌并置顶，不改变当前账号。 */
    public static synchronized void upsert(LoginResult login, String refreshToken) {
        if (prefs == null || login == null || login.getAccountId() == null) {
            return;
        }
        List<Account> accounts = read();
        Account account = findIn(accounts, login.getAccountId());
        if (account == null) {
            account = new Account(login.getAccountId());
        }
        account.phone = login.getPhone();
        account.roles = new ArrayList<>(login.getRoles());
        account.accessToken = login.getAccessToken();
        account.accessExpiresAt = login.getAccessExpiresAt();
        if (refreshToken != null && !refreshToken.isEmpty()) {
            account.refreshToken = refreshToken;
        }
        account.updatedAt = System.currentTimeMillis();
        account.expired = false;
        account.expiredReason = "";
        accounts.remove(account);
        accounts.add(0, account);
        write(accounts);
    }

    /** 记录登录时输入的完整手机号，仅用于过期后重新登录时预填。 */
    public static synchronized void setLoginPhone(String accountId, String phone) {
        if (phone == null || phone.isEmpty()) {
            return;
        }
        update(accountId, account -> account.loginPhone = phone);
    }

    /** 把当前内存会话同步回账号记录，角色变化与内存中的新 access 不会丢。 */
    public static synchronized void syncFromSession(LoginResult session) {
        if (prefs == null || session == null || session.getAccountId() == null) {
            return;
        }
        List<Account> accounts = read();
        Account account = findIn(accounts, session.getAccountId());
        if (account == null) {
            account = new Account(session.getAccountId());
            accounts.add(0, account);
        }
        account.phone = session.getPhone();
        account.roles = new ArrayList<>(session.getRoles());
        account.accessToken = session.getAccessToken();
        account.accessExpiresAt = session.getAccessExpiresAt();
        account.updatedAt = System.currentTimeMillis();
        write(accounts);
    }

    /** 设为当前账号，并回写单账号会话镜像，冷启动恢复链路继续复用。 */
    public static synchronized void activate(String accountId) {
        if (prefs == null || accountId == null || accountId.isEmpty()) {
            return;
        }
        Account account = find(accountId);
        if (account == null) {
            return;
        }
        prefs.edit().putString(KEY_ACTIVE, accountId).apply();
        PersistentSessionStore.save(account.accountId, account.phone,
                account.roles, account.refreshToken);
    }

    public static synchronized String getActiveId() {
        return prefs == null ? "" : prefs.getString(KEY_ACTIVE, "");
    }

    public static synchronized Account getActive() {
        return find(getActiveId());
    }

    public static synchronized List<Account> list() {
        return Collections.unmodifiableList(read());
    }

    public static synchronized Account find(String accountId) {
        if (accountId == null || accountId.isEmpty()) {
            return null;
        }
        return findIn(read(), accountId);
    }

    /** 续期失败时标记失效，记录保留在列表中；reason 区分过期、冻结、注销。 */
    public static synchronized void markExpired(String accountId, String reason) {
        String normalized = reason == null || reason.isEmpty() ? REASON_EXPIRED : reason;
        update(accountId, account -> {
            account.expired = true;
            account.expiredReason = normalized;
        });
    }

    /** 续期成功后更新该账号的 access 与更新时间。 */
    public static synchronized void updateTokens(String accountId, String accessToken,
                                                 String accessExpiresAt) {
        update(accountId, account -> {
            account.accessToken = accessToken;
            account.accessExpiresAt = accessExpiresAt;
            account.updatedAt = System.currentTimeMillis();
            account.expired = false;
            account.expiredReason = "";
        });
    }

    /** 续期成功且服务端轮换了 refresh 时，只更新对应账号的 refresh。 */
    public static synchronized void updateRefreshToken(String accountId, String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            return;
        }
        update(accountId, account -> account.refreshToken = refreshToken);
    }

    /** 缓存物流岗位，供账号切换页直接展示，避免逐账号拉 staff/me。 */
    public static synchronized void updateStaffRole(String accountId, int staffRole) {
        update(accountId, account -> account.staffRole = staffRole);
    }

    /** 缓存员工归属网点名，供账号切换页作为附属信息展示；普通账号为空。 */
    public static synchronized void updateSiteName(String accountId, String siteName) {
        update(accountId, account -> account.siteName = siteName == null ? "" : siteName);
    }

    /** 补写角色，用于后台授予物流员工后自愈本地缓存。 */
    public static synchronized void addRole(String accountId, int role) {
        update(accountId, account -> {
            if (!account.roles.contains(role)) {
                account.roles.add(role);
            }
        });
    }

    /** 缓存昵称，供账号切换页展示；空串表示未设置。 */
    public static synchronized void updateNickname(String accountId, String nickname) {
        update(accountId, account -> account.nickname = nickname == null ? "" : nickname);
    }

    /** 退出登录时只移除指定账号，其他账号保留。 */
    public static synchronized void remove(String accountId) {
        if (prefs == null || accountId == null || accountId.isEmpty()) {
            return;
        }
        List<Account> accounts = read();
        Account account = findIn(accounts, accountId);
        if (account == null) {
            return;
        }
        accounts.remove(account);
        write(accounts);
        if (accountId.equals(prefs.getString(KEY_ACTIVE, ""))) {
            prefs.edit().remove(KEY_ACTIVE).apply();
        }
    }

    private static void update(String accountId, Updater updater) {
        if (prefs == null || accountId == null || accountId.isEmpty()) {
            return;
        }
        List<Account> accounts = read();
        Account account = findIn(accounts, accountId);
        if (account == null) {
            return;
        }
        updater.apply(account);
        write(accounts);
    }

    private static Account findIn(List<Account> accounts, String accountId) {
        for (Account account : accounts) {
            if (accountId.equals(account.accountId)) {
                return account;
            }
        }
        return null;
    }

    private static List<Account> read() {
        List<Account> accounts = new ArrayList<>();
        if (prefs == null) {
            return accounts;
        }
        String raw = prefs.getString(KEY_ACCOUNTS, "");
        if (raw.isEmpty()) {
            return accounts;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.optJSONObject(i);
                if (json == null || json.optString("accountId", "").isEmpty()) {
                    continue;
                }
                Account account = new Account(json.optString("accountId", ""));
                account.phone = json.optString("phone", "");
                account.loginPhone = json.optString("loginPhone", "");
                account.nickname = json.optString("nickname", "");
                account.roles = roles(json.optJSONArray("roles"));
                account.staffRole = json.optInt("staffRole", 0);
                account.siteName = json.optString("siteName", "");
                account.accessToken = json.optString("accessToken", "");
                account.accessExpiresAt = json.optString("accessExpiresAt", "");
                account.refreshToken = json.optString("refreshToken", "");
                account.updatedAt = json.optLong("updatedAt", 0L);
                account.expired = json.optBoolean("expired", false);
                account.expiredReason = json.optString("expiredReason", "");
                accounts.add(account);
            }
        } catch (JSONException ignored) {
            // 脏数据按空列表处理，用户可重新登录
        }
        return accounts;
    }

    private static void write(List<Account> accounts) {
        if (prefs == null) {
            return;
        }
        JSONArray array = new JSONArray();
        for (Account account : accounts) {
            JSONObject json = new JSONObject();
            try {
                json.put("accountId", account.accountId);
                json.put("phone", account.phone);
                json.put("loginPhone", account.loginPhone);
                json.put("nickname", account.nickname);
                json.put("roles", new JSONArray(account.roles));
                json.put("staffRole", account.staffRole);
                json.put("siteName", account.siteName);
                json.put("accessToken", account.accessToken);
                json.put("accessExpiresAt", account.accessExpiresAt);
                json.put("refreshToken", account.refreshToken);
                json.put("updatedAt", account.updatedAt);
                json.put("expired", account.expired);
                json.put("expiredReason", account.expiredReason);
            } catch (JSONException ignored) {
                continue;
            }
            array.put(json);
        }
        prefs.edit().putString(KEY_ACCOUNTS, array.toString()).apply();
    }

    private static List<Integer> roles(JSONArray array) {
        List<Integer> roles = new ArrayList<>();
        if (array == null) {
            return roles;
        }
        for (int i = 0; i < array.length(); i++) {
            roles.add(array.optInt(i));
        }
        return roles;
    }

    private interface Updater {
        void apply(Account account);
    }

    /** 账号快照；手机号本身已是后端脱敏后的值。 */
    public static final class Account {
        private final String accountId;
        private String phone;
        private String loginPhone;
        private String nickname;
        private List<Integer> roles;
        private String accessToken;
        private String accessExpiresAt;
        private String refreshToken;
        private long updatedAt;
        private int staffRole;
        private String siteName;
        private boolean expired;
        private String expiredReason;

        private Account(String accountId) {
            this.accountId = accountId;
            this.phone = "";
            this.loginPhone = "";
            this.nickname = "";
            this.roles = new ArrayList<>();
            this.accessToken = "";
            this.accessExpiresAt = "";
            this.refreshToken = "";
            this.staffRole = 0;
            this.siteName = "";
            this.expiredReason = "";
        }

        public String getAccountId() {
            return this.accountId;
        }

        public String getPhone() {
            return this.phone;
        }

        /** 登录时输入的完整手机号；旧数据可能为空。 */
        public String getLoginPhone() {
            return this.loginPhone;
        }

        public String getNickname() {
            return this.nickname;
        }

        public List<Integer> getRoles() {
            return Collections.unmodifiableList(this.roles);
        }

        /** 物流岗位：1快递员 2客服 3司机；0 表示未缓存。 */
        public int getStaffRole() {
            return this.staffRole;
        }

        /** 员工归属网点名；普通账号为空。 */
        public String getSiteName() {
            return this.siteName;
        }

        public String getAccessToken() {
            return this.accessToken;
        }

        public String getAccessExpiresAt() {
            return this.accessExpiresAt;
        }

        public String getRefreshToken() {
            return this.refreshToken;
        }

        public long getUpdatedAt() {
            return this.updatedAt;
        }

        public boolean isExpired() {
            return this.expired;
        }

        /** TOKEN_EXPIRED / FROZEN / CLOSED；空值按 TOKEN_EXPIRED 处理。 */
        public String getExpiredReason() {
            return this.expiredReason == null || this.expiredReason.isEmpty()
                    ? REASON_EXPIRED : this.expiredReason;
        }
    }
}
