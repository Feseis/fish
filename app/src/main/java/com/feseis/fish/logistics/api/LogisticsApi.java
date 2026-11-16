package com.feseis.fish.logistics.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.logistics.model.AddressDraft;
import com.feseis.fish.logistics.model.CancelReason;
import com.feseis.fish.logistics.model.ItemCategory;
import com.feseis.fish.logistics.model.Poi;
import com.feseis.fish.logistics.model.PriceQuote;
import com.feseis.fish.logistics.model.RegeoResult;
import com.feseis.fish.logistics.model.StaffApplyResult;
import com.feseis.fish.logistics.model.StaffMe;
import com.feseis.fish.logistics.model.UserAddress;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillCreated;
import com.feseis.fish.logistics.model.WaybillDraft;
import com.feseis.fish.logistics.model.WaybillTrace;

import java.util.List;

/**
 * 物流服务接口：员工入职与地址簿。
 */
public interface LogisticsApi {

    void applyStaff(String voucherCode, String applyRemark,
                    ApiCallback<StaffApplyResult> callback);

    void listAddresses(ApiCallback<List<UserAddress>> callback);

    void createAddress(AddressDraft draft, ApiCallback<UserAddress> callback);

    void updateAddress(String userAddressId, AddressDraft draft,
                       ApiCallback<UserAddress> callback);

    void deleteAddress(String userAddressId, ApiCallback<Void> callback);

    void regeo(double lng, double lat, ApiCallback<RegeoResult> callback);

    void searchAddressPois(String keyword, String city, ApiCallback<List<Poi>> callback);

    /** 运费试算。declaredValue 传 0 表示不保价。 */
    void quote(String senderAdcode, String receiverAdcode, double itemWeight,
               double declaredValue, ApiCallback<PriceQuote> callback);

    /** 下单。寄付会在下单事务内同步创建支付单。 */
    void createWaybill(WaybillDraft draft, ApiCallback<WaybillCreated> callback);

    /** 物品类别字典，公开接口。 */
    void listItemCategories(ApiCallback<List<ItemCategory>> callback);

    /** 当前账号运单列表，按创建时间倒序。 */
    void listWaybills(int page, int size, ApiCallback<List<Waybill>> callback);

    void getWaybill(String waybillId, ApiCallback<Waybill> callback);

    void listTraces(String waybillId, ApiCallback<List<WaybillTrace>> callback);

    void cancelWaybill(String waybillId, int cancelReasonId, String remark,
                       ApiCallback<Void> callback);

    /** 当前账号的在职员工信息；无员工记录时返回 STAFF_FORBIDDEN。 */
    void getStaffMe(ApiCallback<StaffMe> callback);

    /** 按指定账号的 access 查询员工信息，不依赖当前会话。 */
    void getStaffMe(String accessToken, ApiCallback<StaffMe> callback);

    /** 本网点待揽收列表，按创建时间升序。 */
    void listPickupWaybills(int page, int size, ApiCallback<List<Waybill>> callback);

    /** 核验揽收：运单号 + 用户发货码。 */
    void verifyPickup(String waybillNo, String pickupCode, ApiCallback<Void> callback);

    /** 取消原因字典，公开接口。 */
    void listCancelReasons(ApiCallback<List<CancelReason>> callback);
}
