package com.feseis.fish.payment.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.api.Json;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.payment.model.PaymentOrder;
import me.feseis.fish.contract.AuthHeaders;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 支付服务真实实现。基址取认证服务主机 + 8083；支付服务当前无鉴权，仍带 Bearer。
 */
public final class HttpPaymentApi implements PaymentApi {

    private static final String PAYMENT_PORT = "8083";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 8000;

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public HttpPaymentApi(Context context) {
        this.context = context;
    }

    @Override
    public void findByBiz(int bizType, String bizId, ApiCallback<List<PaymentOrder>> callback) {
        String path = "/payment/orders?bizType=" + bizType + "&bizId=" + encode(bizId);
        this.send("GET", path, text -> {
            JSONArray array = new JSONArray(text);
            List<PaymentOrder> orders = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                orders.add(toOrder(array.getJSONObject(i)));
            }
            return orders;
        }, callback);
    }

    @Override
    public void mockPay(String paymentId, ApiCallback<PaymentOrder> callback) {
        this.send("POST", "/payment/orders/" + paymentId + "/mock-pay",
                text -> toOrder(new JSONObject(text)), callback);
    }

    @Override
    public void sync(String paymentId, ApiCallback<PaymentOrder> callback) {
        this.send("POST", "/payment/orders/" + paymentId + "/sync",
                text -> toOrder(new JSONObject(text)), callback);
    }

    @Override
    public void findById(String paymentId, ApiCallback<PaymentOrder> callback) {
        this.send("GET", "/payment/orders/" + paymentId,
                text -> toOrder(new JSONObject(text)), callback);
    }

    @Override
    public void arrears(String phone, ApiCallback<java.util.List<PaymentOrder>> callback) {
        this.send("GET", "/payment/arrears?phone=" + encode(phone), text -> {
            org.json.JSONArray array = new org.json.JSONArray(text);
            java.util.List<PaymentOrder> orders = new java.util.ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                orders.add(toOrder(array.getJSONObject(i)));
            }
            return orders;
        }, callback);
    }

    private <T> void send(String method, String path, BodyParser<T> parser,
                          ApiCallback<T> callback) {
        this.send(method, path, null, parser, callback);
    }

    private <T> void send(String method, String path, JSONObject payload,
                          BodyParser<T> parser, ApiCallback<T> callback) {
        String host = AuthEndpoint.host(this.context);
        if (host.isEmpty()) {
            this.mainHandler.post(() -> callback.onResult(ApiResult.<T>failure(
                    new AuthError(AuthError.ENDPOINT_MISSING,
                            AuthError.ENDPOINT_MISSING_MESSAGE))));
            return;
        }
        String base = AuthEndpoint.scheme(this.context) + "://" + host + ":" + PAYMENT_PORT;

        this.executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(base + path).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestProperty("Accept", "application/json");
                LoginResult session = SessionStore.get().getSession();
                if (session != null && session.getAccessToken() != null) {
                    connection.setRequestProperty(AuthHeaders.AUTHORIZATION,
                            AuthHeaders.BEARER_PREFIX + session.getAccessToken());
                }
                if (payload != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type",
                            "application/json; charset=utf-8");
                    try (OutputStream out = connection.getOutputStream()) {
                        out.write(payload.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }

                int status = connection.getResponseCode();
                String text = readAll(status >= 400
                        ? connection.getErrorStream() : connection.getInputStream());
                if (status >= 200 && status < 300) {
                    this.deliver(ApiResult.success(parser.parse(text)), callback);
                } else {
                    this.deliver(ApiResult.<T>failure(toError(status, text)), callback);
                }
            } catch (JSONException e) {
                this.deliver(ApiResult.<T>failure(
                        new AuthError(AuthError.INTERNAL, "响应解析失败")), callback);
            } catch (Exception e) {
                String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                this.deliver(ApiResult.<T>failure(
                        new AuthError(AuthError.NETWORK, reason)), callback);
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private <T> void deliver(ApiResult<T> result, ApiCallback<T> callback) {
        this.mainHandler.post(() -> callback.onResult(result));
    }

    @Override
    public void switchChannel(String paymentId, int payChannel,
                              ApiCallback<PaymentOrder> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("payChannel", payChannel);
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        this.send("POST", "/payment/orders/" + encode(paymentId) + "/switch-channel",
                body, text -> toOrder(new JSONObject(text)), callback);
    }

    @Override
    public void appPay(String paymentId, ApiCallback<String> callback) {
        this.send("POST", "/payment/orders/" + encode(paymentId) + "/app-pay",
                text -> new JSONObject(text).optString("orderStr", ""), callback);
    }

    private static PaymentOrder toOrder(JSONObject json) {
        return new PaymentOrder(
                json.optString("paymentId", ""),
                json.optString("paymentNo", ""),
                Json.decimal(json, "amount"),
                json.optInt("payChannel", 1),
                json.optInt("status", 0),
                json.optString("expireAt", ""),
                Json.text(json, "qrCode"),
                json.optBoolean("payable", false));
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private static AuthError toError(int status, String text) {
        String code = "";
        String detail = "";
        try {
            JSONObject json = new JSONObject(text);
            code = json.optString("code", "");
            detail = json.optString("detail", "");
        } catch (JSONException ignored) {
            // 非 problem+json，走下面的兜底
        }
        if (code.isEmpty()) {
            if (status == 404) {
                code = AuthError.NOT_FOUND;
            } else if (status >= 500) {
                code = AuthError.INTERNAL;
            } else {
                code = AuthError.INVALID_PARAM;
            }
        }
        if (detail.isEmpty()) {
            detail = "请求失败（HTTP " + status + "）";
        }
        return new AuthError(code, detail);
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

    private interface BodyParser<T> {
        T parse(String text) throws JSONException;
    }
}
