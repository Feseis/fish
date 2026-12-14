package com.feseis.fish.logistics.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.api.Json;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.model.AddressDraft;
import com.feseis.fish.logistics.model.AiAddressDraft;
import com.feseis.fish.logistics.model.AiChatMessage;
import com.feseis.fish.logistics.model.AiOption;
import com.feseis.fish.logistics.model.AiOrderChatRequest;
import com.feseis.fish.logistics.model.AiOrderChatResponse;
import com.feseis.fish.logistics.model.AiOrderDraft;
import com.feseis.fish.logistics.model.AiQuote;
import com.feseis.fish.logistics.model.BatchDeliveryResult;
import com.feseis.fish.logistics.model.BatchPickupResult;
import com.feseis.fish.logistics.model.CancelReason;
import com.feseis.fish.logistics.model.Claim;
import com.feseis.fish.logistics.model.DeliveryTask;
import com.feseis.fish.logistics.model.DeliveryTaskItem;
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
import com.feseis.fish.logistics.model.WorkSummary;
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

import static com.feseis.fish.core.api.Json.text;

/**
 * 物流服务真实实现。基址取认证服务主机 + 8082，Bearer 取自会话。
 */
public final class HttpLogisticsApi implements LogisticsApi {

    private static final String LOGISTICS_PORT = "8082";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 8000;
    private static final int BATCH_READ_TIMEOUT_MS = 60000;
    private static final int SIGN_READ_TIMEOUT_MS = 30000;
    private static final int AI_READ_TIMEOUT_MS = 30000;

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
    public void aiOrderChat(AiOrderChatRequest request, ApiCallback<AiOrderChatResponse> callback) {
        JSONObject body = new JSONObject();
        try {
            JSONArray messages = new JSONArray();
            for (AiChatMessage message : request.getMessages()) {
                JSONObject item = new JSONObject();
                put(item, "role", message.getRole());
                put(item, "content", message.getContent());
                messages.put(item);
            }
            body.put("messages", messages);
            body.put("draft", toAiDraftBody(request.getDraft()));
            if (request.getSelection() != null) {
                JSONObject selection = new JSONObject();
                put(selection, "field", request.getSelection().getField());
                put(selection, "poiId", request.getSelection().getPoiId());
                if (request.getSelection().getCategoryId() != null) {
                    selection.put("categoryId", request.getSelection().getCategoryId());
                }
                body.put("selection", selection);
            }
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        send("POST", "/logistics/ai/orders/chat", body,
                text -> toAiChatResponse(new JSONObject(text)), callback, AI_READ_TIMEOUT_MS);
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
                    text(json, "formattedAddress"),
                    text(json, "province"),
                    text(json, "city"),
                    text(json, "district"),
                    text(json, "adcode"),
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
                    Json.decimal(json, "freightAmount"),
                    Json.decimal(json, "totalAmount"));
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
                        text(json, "productName"),
                        Json.decimal(json, "coverageAmount"),
                        Json.decimal(json, "premiumAmount")));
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
                    text(json, "waybillId"),
                    text(json, "waybillNo"),
                    json.optInt("status", 0),
                    Json.decimal(json, "totalAmount"));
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
                        text(json, "categoryName")));
            }
            return categories;
        }, callback);
    }

    @Override
    public void listWaybills(int page, int size, String tab, String scope, String keyword,
                             ApiCallback<List<Waybill>> callback) {
        String filter = tab == null || tab.isEmpty() ? "all" : tab;
        String listScope = scope == null || scope.isEmpty() ? "all" : scope;
        String path = "/logistics/waybill?page=" + page + "&size=" + size
                + "&tab=" + filter + "&scope=" + listScope;
        String trimmed = keyword == null ? "" : keyword.trim();
        if (!trimmed.isEmpty()) {
            path = path + "&keyword=" + encode(trimmed);
        }
        send("GET", path, null, text -> {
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
        String base = AuthEndpoint.scheme(this.context) + "://" + host + ":" + LOGISTICS_PORT;
        this.executor.execute(() -> {
            try {
                Response response = this.execute("GET", base + "/logistics/staff/me",
                        null, accessToken, READ_TIMEOUT_MS);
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
    public void getWorkSummary(ApiCallback<WorkSummary> callback) {
        send("GET", "/logistics/staff/work-summary", null, text -> {
            JSONObject json = new JSONObject(text);
            return new WorkSummary(
                    json.optInt("pickupCount", 0),
                    json.optInt("deliveryTaskCount", 0),
                    json.optInt("returnSignCount", 0),
                    json.optInt("activeHandoverCount", 0));
        }, callback);
    }

    @Override
    public void listPickupWaybills(int page, int size, String keyword,
                                   ApiCallback<List<Waybill>> callback) {
        String path = "/logistics/staff/waybills/pickup?page=" + page + "&size=" + size;
        String trimmed = keyword == null ? "" : keyword.trim();
        if (!trimmed.isEmpty()) {
            path = path + "&keyword=" + encode(trimmed);
        }
        send("GET", path, null, text -> {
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
    public void pickupAll(ApiCallback<BatchPickupResult> callback) {
        send("POST", "/logistics/staff/waybills/pickup/all", null, text -> {
            JSONObject json = new JSONObject(text);
            List<BatchPickupResult.Item> picked = new ArrayList<>();
            JSONArray pickedArray = json.optJSONArray("picked");
            if (pickedArray != null) {
                for (int i = 0; i < pickedArray.length(); i++) {
                    JSONObject item = pickedArray.getJSONObject(i);
                    picked.add(new BatchPickupResult.Item(Json.text(item, "waybillId"),
                            Json.text(item, "waybillNo"), item.optInt("status", 0)));
                }
            }
            List<BatchPickupResult.Failure> failures = new ArrayList<>();
            JSONArray failureArray = json.optJSONArray("failures");
            if (failureArray != null) {
                for (int i = 0; i < failureArray.length(); i++) {
                    JSONObject item = failureArray.getJSONObject(i);
                    failures.add(new BatchPickupResult.Failure(Json.text(item, "waybillNo"),
                            Json.text(item, "message")));
                }
            }
            return new BatchPickupResult(Json.text(json, "siteCode"),
                    Json.text(json, "siteName"), json.optInt("pickedCount", 0),
                    json.optInt("failedCount", 0), picked, failures);
        }, callback, BATCH_READ_TIMEOUT_MS);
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
                text -> null, callback, SIGN_READ_TIMEOUT_MS);
    }

    @Override
    public void startDelivery(String waybillId, ApiCallback<Void> callback) {
        send("POST", "/logistics/waybill/" + waybillId + "/deliver/start", null,
                text -> null, callback);
    }

    @Override
    public void deliver(String waybillId, int signType, String signName, String signPhone,
                        String receiverCode, ApiCallback<Void> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("signType", signType);
        } catch (JSONException ignored) {
            // 常量键，不会触发
        }
        put(body, "signName", signName);
        put(body, "signPhone", signPhone);
        put(body, "receiverCode", receiverCode);
        send("POST", "/logistics/waybill/" + waybillId + "/deliver", body, text -> null,
                callback, SIGN_READ_TIMEOUT_MS);
    }

    @Override
    public void deliver(String waybillId, int signType, String signName, String signPhone,
                        ApiCallback<Void> callback) {
        this.deliver(waybillId, signType, signName, signPhone, null, callback);
    }

    @Override
    public void deliverFail(String waybillId, ApiCallback<Void> callback) {
        send("POST", "/logistics/waybill/" + waybillId + "/deliver/fail", null,
                text -> null, callback, SIGN_READ_TIMEOUT_MS);
    }

    @Override
    public void listDeliveryTasks(ApiCallback<List<DeliveryTask>> callback) {
        send("GET", "/logistics/staff/delivery-tasks", null, text -> {
            JSONArray array = new JSONArray(text);
            List<DeliveryTask> tasks = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                tasks.add(toDeliveryTask(array.getJSONObject(i)));
            }
            return tasks;
        }, callback);
    }

    @Override
    public void getDeliveryTask(String deliveryTaskId, ApiCallback<DeliveryTask> callback) {
        send("GET", "/logistics/staff/delivery-tasks/" + deliveryTaskId, null,
                text -> toDeliveryTask(new JSONObject(text)), callback);
    }

    @Override
    public void startDeliveryTask(String deliveryTaskId, ApiCallback<Void> callback) {
        send("POST", "/logistics/staff/delivery-tasks/" + deliveryTaskId + "/start", null,
                text -> null, callback, BATCH_READ_TIMEOUT_MS);
    }

    @Override
    public void finishDeliveryTask(String deliveryTaskId, ApiCallback<Void> callback) {
        send("POST", "/logistics/staff/delivery-tasks/" + deliveryTaskId + "/finish", null,
                text -> null, callback, SIGN_READ_TIMEOUT_MS);
    }

    @Override
    public void batchDeliver(String deliveryTaskId,
                             ApiCallback<BatchDeliveryResult> callback) {
        send("POST", "/logistics/staff/delivery-tasks/" + deliveryTaskId + "/batch-deliver",
                null, text -> {
                    JSONObject json = new JSONObject(text);
                    return new BatchDeliveryResult(
                            json.optInt("signed", 0),
                            json.optInt("skipped", 0),
                            json.optInt("failed", 0),
                            json.optBoolean("completed", false));
                }, callback, BATCH_READ_TIMEOUT_MS);
    }

    @Override
    public void listStaffHandovers(String scope, ApiCallback<List<StaffHandover>> callback) {
        String filter = scope == null || scope.isEmpty() ? "active" : scope;
        send("GET", "/logistics/staff/handovers?scope=" + encode(filter), null, text -> {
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
                        text(json, "actionName"),
                        json.optInt("statusAfter", 0),
                        text(json, "operatorName"),
                        text(json, "occurredAt"),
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
                        text(json, "reasonName")));
            }
            return reasons;
        }, callback);
    }

    private static AiOrderChatResponse toAiChatResponse(JSONObject json) {
        JSONObject draftJson = json.optJSONObject("draft");
        AiOrderDraft draft = draftJson == null ? null : new AiOrderDraft(
                toAiAddressDraft(draftJson.optJSONObject("sender")),
                toAiAddressDraft(draftJson.optJSONObject("receiver")),
                Json.text(draftJson, "itemName"),
                draftJson.isNull("categoryId") ? null : draftJson.optInt("categoryId", 0),
                Json.text(draftJson, "categoryName"),
                draftJson.isNull("weightKg") ? null : draftJson.optDouble("weightKg", 0),
                Json.text(draftJson, "remark"));

        List<AiOption> options = new ArrayList<>();
        JSONArray optionArray = json.optJSONArray("options");
        if (optionArray != null) {
            for (int i = 0; i < optionArray.length(); i++) {
                JSONObject option = optionArray.optJSONObject(i);
                if (option == null) {
                    continue;
                }
                options.add(new AiOption(
                        Json.text(option, "field"),
                        Json.text(option, "poiId"),
                        option.isNull("categoryId") ? null : option.optInt("categoryId", 0),
                        Json.text(option, "label"),
                        Json.text(option, "address")));
            }
        }

        JSONObject quoteJson = json.optJSONObject("quote");
        AiQuote quote = quoteJson == null ? null : new AiQuote(
                Json.decimal(quoteJson, "freightAmount"),
                Json.decimal(quoteJson, "totalAmount"),
                quoteJson.optInt("relationId", 0));
        return new AiOrderChatResponse(Json.text(json, "assistantMessage"), draft, options, quote,
                json.optBoolean("ready", false));
    }

    private static AiAddressDraft toAiAddressDraft(JSONObject json) {
        if (json == null) {
            return null;
        }
        JSONObject poiJson = json.optJSONObject("poi");
        return new AiAddressDraft(
                Json.text(json, "contactName"),
                Json.text(json, "contactPhone"),
                Json.text(json, "addressText"),
                poiJson == null ? null : toPoi(poiJson));
    }

    private static JSONObject toAiDraftBody(AiOrderDraft draft) throws JSONException {
        JSONObject body = new JSONObject();
        body.put("sender", toAiAddressBody(draft == null ? null : draft.getSender()));
        body.put("receiver", toAiAddressBody(draft == null ? null : draft.getReceiver()));
        if (draft == null) {
            return body;
        }
        put(body, "itemName", draft.getItemName());
        if (draft.getCategoryId() != null) {
            body.put("categoryId", draft.getCategoryId());
        }
        put(body, "categoryName", draft.getCategoryName());
        if (draft.getWeightKg() != null) {
            body.put("weightKg", draft.getWeightKg());
        }
        put(body, "remark", draft.getRemark());
        return body;
    }

    private static JSONObject toAiAddressBody(AiAddressDraft address) throws JSONException {
        JSONObject body = new JSONObject();
        if (address == null) {
            return body;
        }
        put(body, "contactName", address.getContactName());
        put(body, "contactPhone", address.getContactPhone());
        put(body, "addressText", address.getAddressText());
        Poi poi = address.getPoi();
        if (poi != null) {
            JSONObject poiJson = new JSONObject();
            put(poiJson, "poiId", poi.getPoiId());
            put(poiJson, "poiName", poi.getPoiName());
            put(poiJson, "adcode", poi.getAdcode());
            put(poiJson, "province", poi.getProvince());
            put(poiJson, "city", poi.getCity());
            put(poiJson, "district", poi.getDistrict());
            put(poiJson, "address", poi.getAddress());
            poiJson.put("lng", poi.getLng());
            poiJson.put("lat", poi.getLat());
            body.put("poi", poiJson);
        }
        return body;
    }

    private static DeliveryTask toDeliveryTask(JSONObject json) {
        JSONArray array = json.optJSONArray("items");
        List<DeliveryTaskItem> items = new ArrayList<>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                Integer result = item.isNull("result") ? null : item.optInt("result", 0);
                items.add(new DeliveryTaskItem(
                        item.optString("waybillId", ""),
                        text(item, "waybillNo"),
                        item.optInt("sortNo", 0),
                        text(item, "receiverName"),
                        text(item, "receiverPhone"),
                        text(item, "receiverAddress"),
                        text(item, "itemName"),
                        Json.decimal(item, "itemWeight").doubleValue(),
                        item.isNull("payMethod") ? null : item.optInt("payMethod", 0),
                        item.optInt("itemType", DeliveryTaskItem.ITEM_TYPE_FORWARD),
                        item.optBoolean("requiresReceiverCode", false),
                        result,
                        text(item, "resultName"),
                        text(item, "finishedAt")));
            }
        }
        return new DeliveryTask(
                json.optString("deliveryTaskId", ""),
                text(json, "deliveryTaskNo"),
                text(json, "siteCode"),
                json.optString("courierStaffId", ""),
                text(json, "courierName"),
                text(json, "courierPhone"),
                text(json, "areaSummary"),
                json.optInt("status", 0),
                text(json, "statusName"),
                json.optInt("totalItems", 0),
                json.optInt("signedItems", 0),
                json.optInt("failedItems", 0),
                text(json, "createdAt"),
                text(json, "startedAt"),
                text(json, "completedAt"),
                items);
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
    public void getClaim(String claimId, ApiCallback<Claim> callback) {
        send("GET", "/logistics/claims/" + claimId, null,
                text -> toClaim(new JSONObject(text)), callback);
    }

    @Override
    public void cancelClaim(String claimId, ApiCallback<Claim> callback) {
        send("POST", "/logistics/claims/" + claimId + "/cancel", null,
                text -> toClaim(new JSONObject(text)), callback);
    }

    private static Claim toClaim(JSONObject json) {
        return new Claim(
                json.optString("claimId", ""),
                text(json, "claimNo"),
                json.optString("waybillId", ""),
                text(json, "waybillNo"),
                text(json, "applicantName"),
                json.optInt("source", 0),
                json.optInt("claimType", 0),
                Json.decimal(json, "lossAmount"),
                text(json, "claimReason"),
                text(json, "evidencePaths"),
                Json.decimal(json, "coverageAmount"),
                json.optInt("coverageSource", 1),
                json.isNull("approvedAmount") ? null : Json.decimal(json, "approvedAmount"),
                json.optInt("status", 0),
                text(json, "auditOperatorName"),
                text(json, "auditedAt"),
                text(json, "auditRemark"),
                text(json, "payoutNo"),
                text(json, "paidAt"),
                text(json, "createdAt"));
    }

    private static Waybill toWaybill(JSONObject json) {
        JSONObject insurance = json.optJSONObject("insurance");
        return new Waybill(
                json.optString("waybillId", ""),
                text(json, "waybillNo"),
                json.optInt("status", 0),
                text(json, "statusName"),
                json.optInt("bizStatus", 0),
                json.optInt("exceptionStatus", 0),
                json.optInt("exceptionReasonId", -1),
                json.optInt("routeDirection", 1),
                json.optInt("payMethod", 1),
                json.optInt("payStatus", 0),
                toWaybillAddress(json.optJSONObject("sender")),
                toWaybillAddress(json.optJSONObject("receiver")),
                text(json, "itemName"),
                json.optDouble("itemWeight", 0),
                text(insurance, "productName"),
                Json.decimal(insurance, "coverageAmount"),
                Json.decimal(insurance, "premiumAmount"),
                insurance == null ? 0 : insurance.optInt("status", 1),
                Json.decimal(json, "freightAmount"),
                Json.decimal(json, "totalAmount"),
                text(json, "remark"),
                text(json, "createdAt"),
                text(json, "pickupCode"),
                text(json, "receiverCode"),
                json.optBoolean("cancelPending", false),
                json.optBoolean("owner", false),
                json.optBoolean("payable", false),
                json.optBoolean("claimable", false),
                json.optInt("claimCoverageSource", 0),
                json.isNull("claimCoverageLimit")
                        ? null : Json.decimal(json, "claimCoverageLimit"));
    }

    private static WaybillAddress toWaybillAddress(JSONObject json) {
        if (json == null) {
            return new WaybillAddress("", "", "", "", "", "", "");
        }
        return new WaybillAddress(
                text(json, "name"),
                text(json, "phone"),
                text(json, "province"),
                text(json, "city"),
                text(json, "district"),
                text(json, "detailAddr"),
                text(json, "poiName"));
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
        send(method, path, body, parser, callback, READ_TIMEOUT_MS);
    }

    /** 指定读超时的请求；批量操作单独放宽，避免服务端仍在处理时客户端先断开。 */
    private <T> void send(String method, String path, JSONObject body,
                          BodyParser<T> parser, ApiCallback<T> callback, int readTimeoutMs) {
        String host = AuthEndpoint.host(this.context);
        if (host.isEmpty()) {
            this.mainHandler.post(() -> callback.onResult(ApiResult.<T>failure(
                    new AuthError(AuthError.ENDPOINT_MISSING,
                            AuthError.ENDPOINT_MISSING_MESSAGE))));
            return;
        }
        String base = AuthEndpoint.scheme(this.context) + "://" + host + ":" + LOGISTICS_PORT;

        this.executor.execute(() -> {
            try {
                Response response = this.execute(method, base + path, body, readTimeoutMs);
                if (response.status == 401 && SessionStore.get().isLoggedIn()
                        && TokenRefresher.refreshNow()) {
                    response = this.execute(method, base + path, body, readTimeoutMs);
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
    private Response execute(String method, String url, JSONObject body, int readTimeoutMs)
            throws IOException {
        LoginResult session = SessionStore.get().getSession();
        return this.execute(method, url, body,
                session == null ? null : session.getAccessToken(), readTimeoutMs);
    }

    /** 带指定令牌执行；accessToken 为空时不带 Authorization。 */
    private Response execute(String method, String url, JSONObject body, String accessToken,
                             int readTimeoutMs) throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(readTimeoutMs);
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
                text(json, "staffName"),
                json.optInt("staffRole", 0),
                json.optString("siteId", ""),
                text(json, "siteCode"),
                text(json, "siteName"),
                json.optInt("siteType", 0));
    }

    private static StaffApplyResult toStaffApply(JSONObject json) {
        return new StaffApplyResult(
                json.optString("staffId", ""),
                json.optString("staffNo", ""),
                text(json, "staffName"),
                json.optInt("staffRole", 0),
                text(json, "siteCode"),
                text(json, "siteName"),
                text(json, "appliedAt"));
    }

    private static UserAddress toAddress(JSONObject json) {
        return new UserAddress(
                json.optString("userAddressId", ""),
                json.optString("poiId", ""),
                text(json, "poiName"),
                text(json, "adcode"),
                text(json, "province"),
                text(json, "city"),
                text(json, "district"),
                json.optDouble("lng", 0),
                json.optDouble("lat", 0),
                text(json, "contactName"),
                text(json, "contactPhone"),
                text(json, "detailAddr"),
                text(json, "tag"),
                text(json, "createdAt"));
    }

    private static Poi toPoi(JSONObject json) {
        return new Poi(
                json.optString("poiId", ""),
                text(json, "poiName"),
                text(json, "adcode"),
                text(json, "province"),
                text(json, "city"),
                text(json, "district"),
                text(json, "address"),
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
