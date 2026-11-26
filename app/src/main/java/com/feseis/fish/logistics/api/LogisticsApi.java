package com.feseis.fish.logistics.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.logistics.model.AddressDraft;
import com.feseis.fish.logistics.model.CancelReason;
import com.feseis.fish.logistics.model.ItemCategory;
import com.feseis.fish.logistics.model.Poi;
import com.feseis.fish.logistics.model.PriceQuote;
import com.feseis.fish.logistics.model.RegeoResult;
import com.feseis.fish.logistics.model.StaffApplyResult;
import com.feseis.fish.logistics.model.StaffHandover;
import com.feseis.fish.logistics.model.StaffMe;
import com.feseis.fish.logistics.model.UserAddress;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillCancelResult;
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

    /** 手机号短信可达性：查询是否在短信沙盒登记。 */
    void checkPhoneRegistered(String phone, ApiCallback<Boolean> callback);

    /** 运费试算。declaredValue 传 0 表示不保价。 */
    void quote(String senderAdcode, String receiverAdcode, double itemWeight,
               double declaredValue, ApiCallback<PriceQuote> callback);

    /** 下单。寄付会在下单事务内同步创建支付单。 */
    void createWaybill(WaybillDraft draft, ApiCallback<WaybillCreated> callback);

    /** 物品类别字典，公开接口。 */
    void listItemCategories(ApiCallback<List<ItemCategory>> callback);

    /** 当前账号运单列表，按创建时间倒序；tab 见服务端 all/unpaid/pickup/shipping/completed/other。 */
    void listWaybills(int page, int size, String tab, ApiCallback<List<Waybill>> callback);

    void getWaybill(String waybillId, ApiCallback<Waybill> callback);

    void listTraces(String waybillId, ApiCallback<List<WaybillTrace>> callback);

    void cancelWaybill(String waybillId, int cancelReasonId, String remark,
                       ApiCallback<WaybillCancelResult> callback);

    /** 当前账号的在职员工信息；无员工记录时返回 STAFF_FORBIDDEN。 */
    void getStaffMe(ApiCallback<StaffMe> callback);

    /** 按指定账号的 access 查询员工信息，不依赖当前会话。 */
    void getStaffMe(String accessToken, ApiCallback<StaffMe> callback);

    /** 本网点待揽收列表，按创建时间升序。 */
    void listPickupWaybills(int page, int size, ApiCallback<List<Waybill>> callback);

    /** 核验揽收：按运单 ID 与用户发货码，附带身份证照片 Base64。 */
    void verifyPickup(String waybillId, String pickupCode, String photoBase64,
                      ApiCallback<Void> callback);

    /** 本网点派送任务：待派送与派送中。 */
    void listDeliveryWaybills(int page, int size, ApiCallback<List<Waybill>> callback);

    /** 本网点待退回签收。 */
    void listReturnSignWaybills(ApiCallback<List<Waybill>> callback);

    /** 退回签收，仅寄件网点快递员。 */
    void returnSign(String waybillId, ApiCallback<Void> callback);

    /** 开始派送：10 → 4。 */
    void startDelivery(String waybillId, ApiCallback<Void> callback);

    /** 签收：4 → 5。signType 1 本人，2 他人代收。 */
    void deliver(String waybillId, int signType, String signName, String signPhone,
                 ApiCallback<Void> callback);

    /** 投递失败：状态保持 4，只写轨迹。 */
    void deliverFail(String waybillId, ApiCallback<Void> callback);

    /** 司机：分配给我的待发/在途交接单。 */
    void listStaffHandovers(ApiCallback<List<StaffHandover>> callback);

    /** 司机：交接单详情与清单。 */
    void getStaffHandover(String handoverId, ApiCallback<StaffHandover> callback);

    /** 司机：逐票装车。 */
    void loadHandover(String handoverId, String waybillNo, ApiCallback<Void> callback);

    /** 司机：发车。 */
    void departHandover(String handoverId, ApiCallback<Void> callback);

    /** 司机：到达。 */
    void arriveHandover(String handoverId, ApiCallback<Void> callback);

    /** 取消原因字典，公开接口。 */
    void listCancelReasons(ApiCallback<List<CancelReason>> callback);
}
