package com.feseis.fish.auth.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.PersistentSessionStore;
import com.feseis.fish.auth.store.SessionStore;
import me.feseis.fish.contract.AuthHeaders;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 令牌续期：用当前账号的 refresh 换新 access。
 * 多个请求同时 401 时只有第一个真正发起刷新，其余复用三秒内的成功结果。
 * refresh 过期但 access 仍有效时，服务端会顺延 refresh（响应带 Set-Cookie），
 * 因此请求必须带上当前 access。
 */
public final class TokenRefresher {

    public static final int RESULT_OK = 0;
    public static final int RESULT_EXPIRED = 1;
    public static final int RESULT_NETWORK = 2;

    private static final Object LOCK = new Object();
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 8000;
    private static final long REUSE_WINDOW_MS = 3000L;
    private static final String REFRESH_PATH = "/auth/refresh";

    private static Context appContext;
    private static ExecutorService executor;
    private static Handler mainHandler;
    /** 只记录成功时间，读写都不需要网络锁。 */
    private static volatile long lastSuccessAt;
    /** 是否有刷新在途；受 {@link #LOCK} 保护。 */
    private static boolean refreshing;

    private TokenRefresher() {
    }

    public static void init(Context context) {
        appContext = context.getApplicationContext();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    /** 后台线程调用；只关心成功与否，401 重放链路使用。 */
    public static boolean refreshNow() {
        return refreshNowResult() == RESULT_OK;
    }

    /**
     * 静默恢复：首页无内存会话时调用，区分成功、登录过期、网络失败。
     * 网络失败保留本地会话；4xx 才标记账号过期并清会话。
     */
    public static void restore(RestoreCallback callback) {
        executor.execute(() -> {
            int result = refreshNowResult();
            mainHandler.post(() -> callback.onFinished(result));
        });
    }

    private static int refreshNowResult() {
        String refreshToken;
        boolean fromAccount;
        String base;
        String accessToken;
        synchronized (LOCK) {
            // 已有刷新在途时等待其结果，避免并发重复请求
            while (refreshing) {
                try {
                    LOCK.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return RESULT_NETWORK;
                }
            }
            if (System.currentTimeMillis() - lastSuccessAt < REUSE_WINDOW_MS) {
                return RESULT_OK;
            }
            String sessionRefresh = PersistentSessionStore.getRefreshToken();
            AccountStore.Account active = AccountStore.getActive();
            fromAccount = false;
            refreshToken = sessionRefresh;
            if (refreshToken.isEmpty() && active != null) {
                refreshToken = active.getRefreshToken();
                fromAccount = true;
            }
            base = AuthEndpoint.get(appContext);
            if (refreshToken.isEmpty()) {
                clearSession();
                return RESULT_EXPIRED;
            }
            if (base.isEmpty()) {
                // 地址未配置不是登录过期，保留本地会话
                return RESULT_NETWORK;
            }
            accessToken = currentAccessToken();
            refreshing = true;
        }

        // 网络请求在锁外执行，避免长时间持锁阻塞其他续期请求
        try {
            CallResult call = null;
            boolean ioFailed = false;
            try {
                call = execute(base, refreshToken, accessToken);
            } catch (IOException e) {
                ioFailed = true;
            }
            synchronized (LOCK) {
                return publish(call, ioFailed, refreshToken, fromAccount);
            }
        } finally {
            // 无论成功、失败还是意外异常，都要释放在途标记并唤醒等待者
            synchronized (LOCK) {
                refreshing = false;
                LOCK.notifyAll();
            }
        }
    }

    /** 拿到响应后重新加锁：用户已切号/退出则丢弃结果，不覆盖也不复活旧会话。 */
    private static int publish(CallResult call, boolean ioFailed, String refreshToken,
                               boolean fromAccount) {
        if (ioFailed) {
            return RESULT_NETWORK;
        }
        if (call.status < 200 || call.status >= 300) {
            if (call.status >= 400 && call.status < 500) {
                if (isStillWanted(refreshToken, fromAccount)) {
                    markExpiredAndClear(errorCode(call.text));
                }
                return RESULT_EXPIRED;
            }
            return RESULT_NETWORK;
        }
        try {
            JSONObject json = new JSONObject(call.text);
            String accessToken = json.optString("accessToken", "");
            if (accessToken.isEmpty()) {
                if (isStillWanted(refreshToken, fromAccount)) {
                    clearSession();
                }
                return RESULT_EXPIRED;
            }
            if (!isStillWanted(refreshToken, fromAccount)) {
                return RESULT_OK;
            }
            String accessExpiresAt = json.optString("accessExpiresAt", "");
            String rotatedRefresh = extractRefreshToken(call.headers);
            LoginResult current = SessionStore.get().getSession();
            AccountStore.Account fallback = fromAccount ? AccountStore.getActive() : null;
            String accountId = current != null ? current.getAccountId()
                    : fallback != null ? fallback.getAccountId()
                    : PersistentSessionStore.getAccountId();
            String phone = current != null ? current.getPhone()
                    : fallback != null ? fallback.getPhone()
                    : PersistentSessionStore.getPhone();
            List<Integer> roles = current != null ? current.getRoles()
                    : fallback != null ? fallback.getRoles()
                    : PersistentSessionStore.getRoles();
            SessionStore.get().save(new LoginResult(accountId, phone, roles,
                    accessToken, accessExpiresAt));
            AccountStore.updateTokens(accountId, accessToken, accessExpiresAt);
            String latestRefresh = rotatedRefresh == null || rotatedRefresh.isEmpty()
                    ? refreshToken : rotatedRefresh;
            if (rotatedRefresh != null && !rotatedRefresh.isEmpty()) {
                // 轮换制：只更新当前账号，避免多账号串号
                AccountStore.updateRefreshToken(accountId, rotatedRefresh);
                if (accountId.equals(PersistentSessionStore.getAccountId())) {
                    PersistentSessionStore.saveRefreshToken(rotatedRefresh);
                }
            }
            if (fromAccount) {
                // 从账号列表兜底恢复时补齐单账号镜像，下一次冷启动直接可用
                PersistentSessionStore.save(accountId, phone, roles, latestRefresh);
            }
            lastSuccessAt = System.currentTimeMillis();
            return RESULT_OK;
        } catch (JSONException e) {
            if (isStillWanted(refreshToken, fromAccount)) {
                clearSession();
            }
            return RESULT_EXPIRED;
        }
    }

    private static boolean isStillWanted(String refreshToken, boolean fromAccount) {
        if (fromAccount) {
            AccountStore.Account now = AccountStore.getActive();
            return now != null && refreshToken.equals(now.getRefreshToken());
        }
        return refreshToken.equals(PersistentSessionStore.getRefreshToken());
    }

    /** 切换账号后清掉上一账号留下的续期成功复用窗口。 */
    public static void resetReuseWindow() {
        lastSuccessAt = 0;
    }

    /** 异步版本，回调在主线程。 */
    public static void refreshAsync(Callback callback) {
        executor.execute(() -> {
            boolean success = refreshNow();
            mainHandler.post(() -> callback.onFinished(success));
        });
    }

    /**
     * 切换账号前按目标账号续期：不修改当前会话，成功与否交给调用方处理。
     * 回调在主线程，网络错误与登录过期分开，便于界面给出不同提示。
     */
    public static void refreshFor(String refreshToken, String accessToken,
                                  AccountCallback callback) {
        executor.execute(() -> {
            int result = RESULT_NETWORK;
            String reason = "";
            String newAccessToken = "";
            String accessExpiresAt = "";
            String rotatedRefresh = "";
            String base = AuthEndpoint.get(appContext);
            if (refreshToken == null || refreshToken.isEmpty() || base.isEmpty()) {
                result = RESULT_EXPIRED;
                reason = AccountStore.REASON_EXPIRED;
            } else {
                try {
                    CallResult call = execute(base, refreshToken, accessToken);
                    if (call.status >= 200 && call.status < 300) {
                        JSONObject json = new JSONObject(call.text);
                        newAccessToken = json.optString("accessToken", "");
                        accessExpiresAt = json.optString("accessExpiresAt", "");
                        String token = extractRefreshToken(call.headers);
                        rotatedRefresh = token == null ? "" : token;
                        result = newAccessToken.isEmpty() ? RESULT_EXPIRED : RESULT_OK;
                        if (newAccessToken.isEmpty()) {
                            reason = AccountStore.REASON_EXPIRED;
                        }
                    } else if (call.status >= 400 && call.status < 500) {
                        result = RESULT_EXPIRED;
                        reason = errorCode(call.text);
                    }
                } catch (IOException e) {
                    result = RESULT_NETWORK;
                } catch (JSONException e) {
                    result = RESULT_EXPIRED;
                    reason = AccountStore.REASON_EXPIRED;
                }
            }
            int finalResult = result;
            String finalReason = reason;
            String finalToken = newAccessToken;
            String finalExpiresAt = accessExpiresAt;
            String finalRefresh = rotatedRefresh;
            mainHandler.post(() -> callback.onFinished(
                    finalResult, finalReason, finalToken, finalExpiresAt, finalRefresh));
        });
    }

    private static String currentAccessToken() {
        LoginResult current = SessionStore.get().getSession();
        if (current != null && current.getAccessToken() != null) {
            return current.getAccessToken();
        }
        AccountStore.Account active = AccountStore.getActive();
        return active == null ? "" : active.getAccessToken();
    }

    private static CallResult execute(String base, String refreshToken, String accessToken)
            throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(base + REFRESH_PATH).openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cookie", "refresh_token=" + refreshToken);
            if (accessToken != null && !accessToken.isEmpty()) {
                connection.setRequestProperty(AuthHeaders.AUTHORIZATION,
                        AuthHeaders.BEARER_PREFIX + accessToken);
            }
            int status = connection.getResponseCode();
            String text = readAll(status >= 400
                    ? connection.getErrorStream() : connection.getInputStream());
            return new CallResult(status, text, connection.getHeaderFields());
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static void markExpiredAndClear(String reason) {
        String accountId = SessionStore.get().getSession() == null
                ? PersistentSessionStore.getAccountId()
                : SessionStore.get().getSession().getAccountId();
        AccountStore.markExpired(accountId, reason);
        clearSession();
        lastSuccessAt = 0;
    }

    /** 服务端错误体里的 code，用于区分冻结/注销与普通过期。 */
    private static String errorCode(String text) {
        if (text != null && !text.isEmpty()) {
            try {
                String code = new JSONObject(text).optString("code", "");
                if (AccountStore.REASON_FROZEN.equals(code)
                        || AccountStore.REASON_CLOSED.equals(code)) {
                    return code;
                }
            } catch (JSONException ignored) {
                // 非 problem+json，按普通过期处理
            }
        }
        return AccountStore.REASON_EXPIRED;
    }

    private static void clearSession() {
        SessionStore.get().clear();
        PersistentSessionStore.clear();
        lastSuccessAt = 0;
    }

    private static String readAll(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    /** 从 Set-Cookie 中取轮换后的 refresh_token；缺失或格式异常返回 null。 */
    static String extractRefreshToken(Map<String, List<String>> headers) {
        if (headers == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey() == null || !"Set-Cookie".equalsIgnoreCase(entry.getKey())) {
                continue;
            }
            for (String value : entry.getValue()) {
                if (value == null || !value.startsWith("refresh_token=")) {
                    continue;
                }
                int end = value.indexOf(';');
                return end < 0
                        ? value.substring("refresh_token=".length())
                        : value.substring("refresh_token=".length(), end);
            }
        }
        return null;
    }

    private static final class CallResult {
        private final int status;
        private final String text;
        private final Map<String, List<String>> headers;

        private CallResult(int status, String text, Map<String, List<String>> headers) {
            this.status = status;
            this.text = text;
            this.headers = headers;
        }
    }

    public interface Callback {
        void onFinished(boolean success);
    }

    public interface AccountCallback {
        void onFinished(int result, String reason, String accessToken, String accessExpiresAt,
                        String refreshToken);
    }

    public interface RestoreCallback {
        void onFinished(int result);
    }
}
