package com.feseis.fish.logistics.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.model.AddressDraft;
import com.feseis.fish.logistics.model.CancelReason;
import com.feseis.fish.logistics.model.Claim;
import com.feseis.fish.logistics.model.HandoverItem;
import com.feseis.fish.logistics.model.InsuranceProduct;
import com.feseis.fish.logistics.model.ItemCategory;
import com.feseis.fish.logistics.model.Poi;
import com.feseis.fish.logistics.model.PriceQuote;
import com.feseis.fish.logistics.model.RegeoResult;
import com.feseis.fish.logistics.model.StaffApplyResult;
import com.feseis.fish.logistics.model.StaffHandover;
import com.feseis.fish.logistics.model.StaffMe;
import com.feseis.fish.logistics.model.UserAddress;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillAddress;
import com.feseis.fish.logistics.model.WaybillCancelResult;
import com.feseis.fish.logistics.model.WaybillCreated;
import com.feseis.fish.logistics.model.WaybillDraft;
import com.feseis.fish.logistics.model.WaybillTrace;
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
 * 物流服务真实实现。基址取认证服务主机 + 8082，Bearer 取自会话。
 */
public final class HttpLogisticsApi implements LogisticsApi {

    private static final String LOGISTICS_PORT = "8082";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 8000;

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public HttpLogisticsApi(Context context) {
        this.context = context;
    }

    @Override
    public void applyStaff(String voucherCode, String applyRemark,
                           ApiCallback<StaffApplyResult> callback) {
        JSONObject body = new JSONObject();
        put(body, "voucherCode", voucherCode);
        put(body, "applyRemark", applyRemark);
        send("POST", "/logistics/staff/apply", body,
                text -> toStaffApply(new JSONObject(text)), callback);
    }

    @Override
    public void listAddresses(ApiCallback<List<UserAddress>> callback) {
        send("GET", "/logistics/address/user", null, text -> {
            JSONArray array = new JSONArray(text);
            List<UserAddress> addresses = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                addresses.add(toAddress(array.getJSONObject(i)));
            }
            return addresses;
        }, callback);
    }

    @Override
    public void createAddress(AddressDraft draft, ApiCallback<UserAddress> callback) {
        send("POST", "/logistics/address/user", toBody(draft),
                text -> toAddress(new JSONObject(text)), callback);
    }

    @Override
    public void updateAddress(String userAddressId, AddressDraft draft,
                              ApiCallback<UserAddress> callback) {
        send("PUT", "/logistics/address/user/" + userAddressId, toBody(draft),
                text -> toAddress(new JSONObject(text)), callback);
    }

    @Override
    public void deleteAddress(String userAddressId, ApiCallback<Void> callback) {
        send("DELETE", "/logistics/address/user/" + userAddressId, null,
                text -> null, callback);
    }

    @Override
    public void regeo(double lng, double lat, ApiCallback<RegeoResult> callback) {
        String path = "/logistics/address/regeo?lng=" + lng + "&lat=" + lat;
        send("GET", path, null, text -> {
            JSONObject json = new JSONObject(text);
            JSONArray array = json.optJSONArray("pois");
            List<Poi> pois = new ArrayList<>();
            if (array != null) {
                for (int i = 0; i < array.length(); i++) {
                    pois.add(toPoi(array.getJSONObject(i)));
                }
            }
            return new RegeoResult(
                    json.optString("formattedAddress", ""),
                    json.optString("province", ""),
                    json.optString("city", ""),
                    json.optString("district", ""),
                    json.optString("adcode", ""),
                    pois);
        }, callback);
    }

    @Override
    public void searchAddressPois(String keyword, String city, ApiCallback<List<Poi>> callback) {
        String path = "/logistics/address/search?keyword=" + encode(keyword)
                + (city == null || city.isEmpty() ? "" : "&city=" + encode(city));
        send("GET", path, null, text -> {
            JSONArray array = new JSONArray(text);
            List<Poi> pois = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                pois.add(toPoi(array.getJSONObject(i)));
            }
            return pois;
        }, callback);
    }

    @Override
    public void checkPhoneRegistered(String phone, ApiCallback<Boolean> callback) {
        String path = "/logistics/phone/registered?phone=" + encode(phone);
        send("GET", path, null, text -> new JSONObject(text).optBoolean("registered", false),
                callback);
    }

    @Override
    public void quote(String senderAdcode, String receiverAdcode, double itemWeight,
                      ApiCallback<PriceQuote> callback) {
        JSONObject body = new JSONObject();
        put(body, "senderAdcode", senderAdcode);
        put(body, "receiverAdcode", receiverAdcode);
        try {
            body.put("itemWeight", itemWeight);
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        send("POST", "/logistics/price/quote", body, text -> {
            JSONObject json = new JSONObject(text);
            return new PriceQuote(
                    json.optDouble("freightAmount", 0),
                    json.optDouble("totalAmount", 0));
        }, callback);
    }

    @Override
    public void listInsuranceProducts(ApiCallback<List<InsuranceProduct>> callback) {
        send("GET", "/logistics/insurance/products", null, text -> {
            JSONArray array = new JSONArray(text);
            List<InsuranceProduct> products = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                products.add(new InsuranceProduct(
                        json.optLong("insuranceProductId", 0),
                        json.optString("productName", ""),
                        json.optDouble("coverageAmount", 0),
                        json.optDouble("premiumAmount", 0)));
            }
            return products;
        }, callback);
    }

    @Override
    public void createWaybill(WaybillDraft draft, ApiCallback<WaybillCreated> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("sender", toSnapshot(draft.getSender()));
            body.put("receiver", toSnapshot(draft.getReceiver()));
            body.put("itemWeight", draft.getItemWeight());
            if (draft.getInsuranceProductId() != null) {
                body.put("insuranceProductId", draft.getInsuranceProductId());
            }
            body.put("payMethod", draft.getPayMethod());
            body.put("payChannel", draft.getPayChannel());
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        put(body, "itemName", draft.getItemName());
        if (draft.getItemCategoryId() != null) {
            try {
                body.put("itemCategoryId", draft.getItemCategoryId());
            } catch (JSONException ignored) {
                // 常量键，不会触发
            }
        }
        put(body, "remark", draft.getRemark());

        send("POST", "/logistics/waybill", body, text -> {
            JSONObject json = new JSONObject(text);
            return new WaybillCreated(
                    json.optString("waybillId", ""),
                    json.optString("waybillNo", ""),
                    json.optInt("status", 0),
                    json.optDouble("totalAmount", 0));
        }, callback);
    }

    @Override
    public void listItemCategories(ApiCallback<List<ItemCategory>> callback) {
        send("GET", "/logistics/item-categories", null, text -> {
            JSONArray array = new JSONArray(text);
            List<ItemCategory> categories = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                categories.add(new ItemCategory(
                        json.optInt("itemCategoryId", 0),
                        json.optString("categoryName", "")));
            }
            return categories;
        }, callback);
    }

    @Override
    public void listWaybills(int page, int size, String tab,
                             ApiCallback<List<Waybill>> callback) {
        String filter = tab == null || tab.isEmpty() ? "all" : tab;
        send("GET", "/logistics/waybill?page=" + page + "&size=" + size
                + "&tab=" + filter, null, text -> {
            JSONArray array = new JSONArray(text);
            List<Waybill> waybills = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                waybills.add(toWaybill(array.getJSONObject(i)));
            }
            return waybills;
        }, callback);
    }

    @Override
    public void getWaybill(String waybillId, ApiCallback<Waybill> callback) {
        send("GET", "/logistics/waybill/" + waybillId, null,
                text -> toWaybill(new JSONObject(text)), callback);
    }

    @Override
    public void getStaffMe(ApiCallback<StaffMe> callback) {
        send("GET", "/logistics/staff/me", null,
                text -> toStaffMe(new JSONObject(text)), callback);
    }

    /** 指定账号的令牌查询，供登录/切号后立即刷新岗位；不触发当前会话续期重放。 */
    @Override
    public void getStaffMe(String accessToken, ApiCallback<StaffMe> callback) {
        String host = AuthEndpoint.host(this.context);
        if (host.isEmpty()) {
            this.mainHandler.post(() -> callback.onResult(ApiResult.<StaffMe>failure(
                    new AuthError(AuthError.ENDPOINT_MISSING,
                            AuthError.ENDPOINT_MISSING_MESSAGE))));
            return;
        }
        String base = "http://" + host + ":" + LOGISTICS_PORT;
        this.executor.execute(() -> {
            try {
                Response response = this.execute("GET", base + "/logistics/staff/me",
                        null, accessToken);
                if (response.status >= 200 && response.status < 300) {
                    this.deliver(ApiResult.success(toStaffMe(new JSONObject(response.text))),
                            callback);
                } else {
                    this.deliver(ApiResult.<StaffMe>failure(
                            toError(response.status, response.text)), callback);
                }
            } catch (JSONException e) {
                this.deliver(ApiResult.<StaffMe>failure(
                        new AuthError(AuthError.INTERNAL, "响应解析失败")), callback);
            } catch (Exception e) {
                String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                this.deliver(ApiResult.<StaffMe>failure(
                        new AuthError(AuthError.NETWORK, reason)), callback);
            }
        });
    }

    @Override
    public void listPickupWaybills(int page, int size, ApiCallback<List<Waybill>> callback) {
        send("GET", "/logistics/staff/waybills/pickup?page=" + page + "&size=" + size, null, text -> {
            JSONArray array = new JSONArray(text);
            List<Waybill> waybills = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                waybills.add(toWaybill(array.getJSONObject(i)));
            }
            return waybills;
        }, callback);
    }

    @Override
    public void verifyPickup(String waybillId, String pickupCode, String photoBase64,
                             ApiCallback<Void> callback) {
        JSONObject body = new JSONObject();
        put(body, "pickupCode", pickupCode);
        put(body, "photoBase64", photoBase64);
        send("POST", "/logistics/waybill/" + waybillId + "/pickup/verify", body,
                text -> null, callback);
    }

    @Override
    public void listDeliveryWaybills(int page, int size, ApiCallback<List<Waybill>> callback) {
        send("GET", "/logistics/staff/waybills/delivery?page=" + page + "&size=" + size, null, text -> {
            JSONArray array = new JSONArray(text);
            List<Waybill> waybills = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                waybills.add(toWaybill(array.getJSONObject(i)));
            }
            return waybills;
        }, callback);
    }

    @Override
    public void listReturnSignWaybills(ApiCallback<List<Waybill>> callback) {
        send("GET", "/logistics/staff/waybills/return-sign", null, text -> {
            JSONArray array = new JSONArray(text);
            List<Waybill> waybills = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                waybills.add(toWaybill(array.getJSONObject(i)));
            }
            return waybills;
        }, callback);
    }

    @Override
    public void returnSign(String waybillId, ApiCallback<Void> callback) {
        send("POST", "/logistics/waybill/" + waybillId + "/return/sign", null,
                text -> null, callback);
    }

    @Override
    public void startDelivery(String waybillId, ApiCallback<Void> callback) {
        send("POST", "/logistics/waybill/" + waybillId + "/deliver/start", null,
                text -> null, callback);
    }

    @Override
    public void deliver(String waybillId, int signType, String signName, String signPhone,
                        ApiCallback<Void> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("signType", signType);
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        put(body, "signName", signName);
        put(body, "signPhone", signPhone);
        send("POST", "/logistics/waybill/" + waybillId + "/deliver", body, text -> null, callback);
    }

    @Override
    public void deliverFail(String waybillId, ApiCallback<Void> callback) {
        send("POST", "/logistics/waybill/" + waybillId + "/deliver/fail", null,
                text -> null, callback);
    }

    @Override
    public void listStaffHandovers(ApiCallback<List<StaffHandover>> callback) {
        send("GET", "/logistics/staff/handovers", null, text -> {
            JSONArray array = new JSONArray(text);
            List<StaffHandover> handovers = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                handovers.add(toStaffHandover(array.getJSONObject(i)));
            }
            return handovers;
        }, callback);
    }

    @Override
    public void getStaffHandover(String handoverId, ApiCallback<StaffHandover> callback) {
        send("GET", "/logistics/staff/handovers/" + handoverId, null,
                text -> toStaffHandover(new JSONObject(text)), callback);
    }

    @Override
    public void loadHandover(String handoverId, String waybillNo, ApiCallback<Void> callback) {
        JSONObject body = new JSONObject();
        put(body, "waybillNo", waybillNo);
        send("POST", "/logistics/handover/" + handoverId + "/load", body, text -> null, callback);
    }

    @Override
    public void departHandover(String handoverId, ApiCallback<Void> callback) {
        send("POST", "/logistics/handover/" + handoverId + "/depart", null, text -> null, callback);
    }

    @Override
    public void arriveHandover(String handoverId, ApiCallback<Void> callback) {
        send("POST", "/logistics/handover/" + handoverId + "/arrive", null, text -> null, callback);
    }

    @Override
    public void listTraces(String waybillId, ApiCallback<List<WaybillTrace>> callback) {
        send("GET", "/logistics/waybill/" + waybillId + "/trace", null, text -> {
            JSONArray array = new JSONArray(text);
            List<WaybillTrace> traces = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                traces.add(new WaybillTrace(
                        json.optInt("actionId", 0),
                        json.optString("actionName", ""),
                        json.optInt("statusAfter", 0),
                        json.optString("operatorName", ""),
                        json.optString("occurredAt", ""),
                        text(json, "siteCode"),
                        text(json, "siteName")));
            }
            return traces;
        }, callback);
    }

    @Override
    public void cancelWaybill(String waybillId, int cancelReasonId, String remark,
                              ApiCallback<WaybillCancelResult> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("cancelReasonId", cancelReasonId);
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        put(body, "cancelRemark", remark);
        send("POST", "/logistics/waybill/" + waybillId + "/cancel", body,
                text -> {
                    JSONObject json = new JSONObject(text);
                    return new WaybillCancelResult(
                            json.optBoolean("cancelPending", false),
                            json.optInt("status", 0));
                }, callback);
    }

    @Override
    public void listCancelReasons(ApiCallback<List<CancelReason>> callback) {
        send("GET", "/logistics/cancel-reasons", null, text -> {
            JSONArray array = new JSONArray(text);
            List<CancelReason> reasons = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                reasons.add(new CancelReason(
                        json.optInt("cancelReasonId", 0),
                        json.optString("reasonName", "")));
            }
            return reasons;
        }, callback);
    }

    private static String text(JSONObject json, String key) {
        String value = json.optString(key, "");
        return "null".equals(value) ? "" : value;
    }

    private static StaffHandover toStaffHandover(JSONObject json) {
        JSONArray array = json.optJSONArray("items");
        List<HandoverItem> items = new ArrayList<>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                items.add(new HandoverItem(
                        text(item, "waybillId"),
                        text(item, "waybillNo"),
                        text(item, "loadedAt")));
            }
        }
        return new StaffHandover(
                text(json, "handoverId"),
                text(json, "handoverNo"),
                text(json, "lineCode"),
                text(json, "fromSiteName"),
                text(json, "toSiteName"),
                json.optInt("status", 0),
                text(json, "statusName"),
                json.optInt("direction", 1),
                text(json, "vehiclePlate"),
                text(json, "driverName"),
                json.optInt("totalItems", 0),
                json.optInt("loadedItems", 0),
                text(json, "departedAt"),
                text(json, "arrivedAt"),
                items);
    }

    @Override
    public void createClaim(String waybillId, int claimType, double lossAmount, String reason,
                            List<String> evidencePhotos, ApiCallback<Claim> callback) {
        JSONObject body = new JSONObject();
        put(body, "waybillId", waybillId);
        put(body, "claimReason", reason);
        try {
            body.put("claimType", claimType);
            body.put("lossAmount", lossAmount);
            if (evidencePhotos != null && !evidencePhotos.isEmpty()) {
                JSONArray photos = new JSONArray();
                for (String photo : evidencePhotos) {
                    photos.put(photo);
                }
                body.put("evidencePhotos", photos);
            }
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        send("POST", "/logistics/claims", body,
                text -> toClaim(new JSONObject(text)), callback);
    }

    @Override
    public void listClaims(int page, int size, ApiCallback<List<Claim>> callback) {
        send("GET", "/logistics/claims?page=" + page + "&size=" + size, null, text -> {
            JSONArray array = new JSONArray(text);
            List<Claim> claims = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                claims.add(toClaim(array.getJSONObject(i)));
            }
            return claims;
        }, callback);
    }

    @Override
    public void cancelClaim(String claimId, ApiCallback<Claim> callback) {
        send("POST", "/logistics/claims/" + claimId + "/cancel", null,
                text -> toClaim(new JSONObject(text)), callback);
    }

    private static Claim toClaim(JSONObject json) {
        return new Claim(
                json.optString("claimId", ""),
                json.optString("claimNo", ""),
                json.optString("waybillId", ""),
                json.optString("waybillNo", ""),
                json.optInt("claimType", 0),
                json.optDouble("lossAmount", 0),
                json.optDouble("approvedAmount", 0),
                json.optInt("status", 0),
                json.optString("auditRemark", ""),
                json.optString("createdAt", ""));
    }

    private static Waybill toWaybill(JSONObject json) {
        JSONObject insurance = json.optJSONObject("insurance");
        return new Waybill(
                json.optString("waybillId", ""),
                json.optString("waybillNo", ""),
                json.optInt("status", 0),
                json.optString("statusName", ""),
                json.optInt("bizStatus", 0),
                json.optInt("exceptionStatus", 0),
                json.optInt("routeDirection", 1),
                json.optInt("payMethod", 1),
                json.optInt("payStatus", 0),
                toWaybillAddress(json.optJSONObject("sender")),
                toWaybillAddress(json.optJSONObject("receiver")),
                json.optString("itemName", ""),
                json.optDouble("itemWeight", 0),
                insurance == null ? "" : insurance.optString("productName", ""),
                insurance == null ? 0 : insurance.optDouble("coverageAmount", 0),
                insurance == null ? 0 : insurance.optDouble("premiumAmount", 0),
                json.optDouble("freightAmount", 0),
                json.optDouble("totalAmount", 0),
                json.optString("remark", ""),
                json.optString("createdAt", ""),
                json.optString("pickupCode", ""),
                json.optBoolean("cancelPending", false),
                json.optBoolean("owner", false),
                json.optBoolean("payable", false));
    }

    private static WaybillAddress toWaybillAddress(JSONObject json) {
        if (json == null) {
            return new WaybillAddress("", "", "", "", "", "", "");
        }
        return new WaybillAddress(
                json.optString("name", ""),
                json.optString("phone", ""),
                json.optString("province", ""),
                json.optString("city", ""),
                json.optString("district", ""),
                json.optString("detailAddr", ""),
                json.optString("poiName", ""));
    }

    private static JSONObject toSnapshot(UserAddress address) {
        JSONObject json = new JSONObject();
        put(json, "name", address.getContactName());
        put(json, "phone", address.getContactPhone());
        put(json, "adcode", address.getAdcode());
        put(json, "province", address.getProvince());
        put(json, "city", address.getCity());
        put(json, "district", address.getDistrict());
        put(json, "detailAddr", address.getDetailAddr());
        put(json, "poiId", address.getPoiId());
        put(json, "poiName", address.getPoiName());
        try {
            json.put("lng", address.getLng());
            json.put("lat", address.getLat());
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        return json;
    }

    /** 统一请求：GET/DELETE 无请求体，POST/PUT 传 JSON 对象；401 时自动续期并重放一次。 */
    private <T> void send(String method, String path, JSONObject body,
                          BodyParser<T> parser, ApiCallback<T> callback) {
        String host = AuthEndpoint.host(this.context);
        if (host.isEmpty()) {
            this.mainHandler.post(() -> callback.onResult(ApiResult.<T>failure(
                    new AuthError(AuthError.ENDPOINT_MISSING,
                            AuthError.ENDPOINT_MISSING_MESSAGE))));
            return;
        }
        String base = "http://" + host + ":" + LOGISTICS_PORT;

        this.executor.execute(() -> {
            try {
                Response response = this.execute(method, base + path, body);
                if (response.status == 401 && SessionStore.get().isLoggedIn()
                        && TokenRefresher.refreshNow()) {
                    response = this.execute(method, base + path, body);
                }
                if (response.status >= 200 && response.status < 300) {
                    this.deliver(ApiResult.success(parser.parse(response.text)), callback);
                } else {
                    this.deliver(ApiResult.<T>failure(
                            toError(response.status, response.text)), callback);
                }
            } catch (JSONException e) {
                this.deliver(ApiResult.<T>failure(
                        new AuthError(AuthError.INTERNAL, "响应解析失败")), callback);
            } catch (Exception e) {
                String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                this.deliver(ApiResult.<T>failure(
                        new AuthError(AuthError.NETWORK, reason)), callback);
            }
        });
    }

    /** 执行单次请求，连接在返回前关闭。 */
    private Response execute(String method, String url, JSONObject body) throws IOException {
        LoginResult session = SessionStore.get().getSession();
        return this.execute(method, url, body,
                session == null ? null : session.getAccessToken());
    }

    /** 带指定令牌执行；accessToken 为空时不带 Authorization。 */
    private Response execute(String method, String url, JSONObject body, String accessToken)
            throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");

            if (accessToken != null && !accessToken.isEmpty()) {
                connection.setRequestProperty(AuthHeaders.AUTHORIZATION,
                        AuthHeaders.BEARER_PREFIX + accessToken);
            }

            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }

            int status = connection.getResponseCode();
            String text = readAll(status >= 400
                    ? connection.getErrorStream() : connection.getInputStream());
            return new Response(status, text);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static final class Response {
        private final int status;
        private final String text;

        private Response(int status, String text) {
            this.status = status;
            this.text = text;
        }
    }

    private <T> void deliver(ApiResult<T> result, ApiCallback<T> callback) {
        this.mainHandler.post(() -> callback.onResult(result));
    }

    private static StaffMe toStaffMe(JSONObject json) {
        return new StaffMe(
                json.optString("staffId", ""),
                json.optString("staffNo", ""),
                json.optString("staffName", ""),
                json.optInt("staffRole", 0),
                json.optString("siteId", ""),
                json.optString("siteCode", ""),
                json.optString("siteName", ""),
                json.optInt("siteType", 0));
    }

    private static StaffApplyResult toStaffApply(JSONObject json) {
        return new StaffApplyResult(
                json.optString("staffId", ""),
                json.optString("staffNo", ""),
                json.optString("staffName", ""),
                json.optInt("staffRole", 0),
                json.optString("siteCode", ""),
                json.optString("siteName", ""),
                json.optString("appliedAt", ""));
    }

    private static UserAddress toAddress(JSONObject json) {
        return new UserAddress(
                json.optString("userAddressId", ""),
                json.optString("poiId", ""),
                json.optString("poiName", ""),
                json.optString("adcode", ""),
                json.optString("province", ""),
                json.optString("city", ""),
                json.optString("district", ""),
                json.optDouble("lng", 0),
                json.optDouble("lat", 0),
                json.optString("contactName", ""),
                json.optString("contactPhone", ""),
                json.optString("detailAddr", ""),
                json.optString("tag", ""),
                json.optString("createdAt", ""));
    }

    private static Poi toPoi(JSONObject json) {
        return new Poi(
                json.optString("poiId", ""),
                json.optString("poiName", ""),
                json.optString("adcode", ""),
                json.optString("province", ""),
                json.optString("city", ""),
                json.optString("district", ""),
                json.optString("address", ""),
                json.optDouble("lng", 0),
                json.optDouble("lat", 0));
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private static JSONObject toBody(AddressDraft draft) {
        JSONObject body = new JSONObject();
        put(body, "poiId", draft.getPoiId());
        put(body, "poiName", draft.getPoiName());
        put(body, "adcode", draft.getAdcode());
        put(body, "province", draft.getProvince());
        put(body, "city", draft.getCity());
        put(body, "district", draft.getDistrict());
        put(body, "contactName", draft.getContactName());
        put(body, "contactPhone", draft.getContactPhone());
        put(body, "detailAddr", draft.getDetailAddr());
        put(body, "tag", draft.getTag());
        try {
            body.put("lng", draft.getLng());
            body.put("lat", draft.getLat());
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        return body;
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

    private static void put(JSONObject body, String key, String value) {
        try {
            body.put(key, value);
        } catch (JSONException ignored) {
            // key 为常量，不会触发
        }
    }

    private interface BodyParser<T> {
        T parse(String text) throws JSONException;
    }
}
