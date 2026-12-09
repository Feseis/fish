package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WaybillRow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface WaybillMapper {

    @Insert("INSERT INTO waybill (waybill_id, waybill_no, auth_account_id, "
            + "sender_name, sender_phone, sender_province, sender_city, sender_district, sender_detail_addr, "
            + "sender_adcode, sender_poi_id, sender_poi_name, sender_lng, sender_lat, "
            + "receiver_name, receiver_phone, receiver_province, receiver_city, receiver_district, receiver_detail_addr, "
            + "receiver_adcode, receiver_poi_id, receiver_poi_name, receiver_lng, receiver_lat, "
            + "item_name, item_category_id, item_weight, "
            + "freight_amount, total_amount, price_rule_id, pay_method, pay_status, status, remark) VALUES ("
            + "#{waybillId}, #{waybillNo}, #{authAccountId}, "
            + "#{senderName}, #{senderPhone}, #{senderProvince}, #{senderCity}, #{senderDistrict}, #{senderDetailAddr}, "
            + "#{senderAdcode}, #{senderPoiId}, #{senderPoiName}, #{senderLng}, #{senderLat}, "
            + "#{receiverName}, #{receiverPhone}, #{receiverProvince}, #{receiverCity}, #{receiverDistrict}, #{receiverDetailAddr}, "
            + "#{receiverAdcode}, #{receiverPoiId}, #{receiverPoiName}, #{receiverLng}, #{receiverLat}, "
            + "#{itemName}, #{itemCategoryId}, #{itemWeight}, "
            + "#{freightAmount}, #{totalAmount}, #{priceRuleId}, #{payMethod}, #{payStatus}, #{status}, #{remark})")
    void insert(WaybillRow row);

    /** 建支付单失败时的补偿删除：运单刚创建且无轨迹/交接单引用。 */
    @Delete("DELETE FROM waybill WHERE waybill_id = #{waybillId}")
    int deleteById(@Param("waybillId") String waybillId);

    /** 支付成功回写。条件更新保证重复投递只生效一次。 */
    @Update("UPDATE waybill SET pay_status = 1 WHERE waybill_id = #{waybillId} AND pay_status = 0")
    int markPaid(@Param("waybillId") String waybillId);

    /** 退款完成回写；只覆盖已支付/无需支付，避免把未支付运单误置为已退款。 */
    @Update("UPDATE waybill SET pay_status = #{payStatus} "
            + "WHERE waybill_id = #{waybillId} AND pay_status IN (1, 2)")
    int updatePayStatus(@Param("waybillId") String waybillId,
                        @Param("payStatus") int payStatus);

    /** 支付成功后写入发货码。只在为空时写，重复投递不换码。 */
    @Update("UPDATE waybill SET pickup_code = #{pickupCode} "
            + "WHERE waybill_id = #{waybillId} AND pickup_code IS NULL")
    int updatePickupCode(@Param("waybillId") String waybillId,
                         @Param("pickupCode") String pickupCode);

    /** 支付成功后写入收件码。只在为空时写，且不能与发货码相同；重复投递不换码。 */
    @Update("UPDATE waybill SET receiver_code = #{receiverCode} "
            + "WHERE waybill_id = #{waybillId} AND receiver_code IS NULL "
            + "AND (pickup_code IS NULL OR pickup_code <> #{receiverCode})")
    int updateReceiverCode(@Param("waybillId") String waybillId,
                           @Param("receiverCode") String receiverCode);

    @Update("UPDATE waybill SET receiver_code_fail_count = receiver_code_fail_count + 1 "
            + "WHERE waybill_id = #{waybillId}")
    int incrementReceiverCodeFail(@Param("waybillId") String waybillId);

    @Update("UPDATE waybill SET receiver_code_locked_until = #{lockedUntil} "
            + "WHERE waybill_id = #{waybillId}")
    int lockReceiverCode(@Param("waybillId") String waybillId,
                         @Param("lockedUntil") java.time.LocalDateTime lockedUntil);

    @Update("UPDATE waybill SET receiver_code_fail_count = 0, receiver_code_locked_until = NULL "
            + "WHERE waybill_id = #{waybillId}")
    int resetReceiverCodeFail(@Param("waybillId") String waybillId);

    /** 单表查询、无 join，列与 Row 属性一一对应，直接用 * 保持可读。 */
    @Select("SELECT * FROM waybill WHERE waybill_id = #{waybillId} AND auth_account_id = #{accountId}")
    Optional<WaybillRow> findOwned(@Param("waybillId") String waybillId,
                                   @Param("accountId") String accountId);

    @Select("SELECT * FROM waybill WHERE waybill_id = #{waybillId}")
    Optional<WaybillRow> findById(@Param("waybillId") String waybillId);

    @Select("SELECT * FROM waybill WHERE waybill_id = #{waybillId} FOR UPDATE")
    Optional<WaybillRow> findByIdForUpdate(@Param("waybillId") String waybillId);

    @Select("SELECT * FROM waybill WHERE waybill_no = #{waybillNo}")
    Optional<WaybillRow> findByNo(@Param("waybillNo") String waybillNo);

    @Select("SELECT * FROM waybill WHERE waybill_no = #{waybillNo} FOR UPDATE")
    Optional<WaybillRow> findByNoForUpdate(@Param("waybillNo") String waybillNo);

    /** 揽收信息回写；状态由 WaybillStateMachine 写入。 */
    @Update("UPDATE waybill SET picked_at = #{pickedAt}, current_site_id = #{siteId} "
            + "WHERE waybill_id = #{waybillId} AND picked_at IS NULL")
    int updatePickedInfo(@Param("waybillId") String waybillId,
                         @Param("siteId") String siteId,
                         @Param("pickedAt") java.time.LocalDateTime pickedAt);

    @Update("UPDATE waybill SET current_site_id = #{siteId} WHERE waybill_id = #{waybillId}")
    int updateCurrentSite(@Param("waybillId") String waybillId,
                          @Param("siteId") String siteId);

    /** 签收信息回写；状态由 WaybillStateMachine 写入。 */
    @Update("UPDATE waybill SET delivered_at = #{deliveredAt}, "
            + "sign_type = #{signType}, sign_name = #{signName}, sign_phone = #{signPhone} "
            + "WHERE waybill_id = #{waybillId} AND delivered_at IS NULL")
    int updateDeliveredInfo(@Param("waybillId") String waybillId,
                            @Param("signType") int signType,
                            @Param("signName") String signName,
                            @Param("signPhone") String signPhone,
                            @Param("deliveredAt") java.time.LocalDateTime deliveredAt);

    @Select("<script>"
            + "SELECT * FROM waybill WHERE (auth_account_id = #{accountId} OR receiver_phone = #{phone}) "
            + "<if test=\"sentOnly\"> AND auth_account_id = #{accountId} </if>"
            + "<if test=\"receivedOnly\"> AND receiver_phone = #{phone} </if>"
            + "<if test=\"ownerOnly\"> AND auth_account_id = #{accountId} </if>"
            + "<if test=\"tabMode == 'normal'\"> AND biz_status = 0 AND exception_status = 0 </if>"
            + "<if test=\"tabMode == 'unpaid'\"> AND biz_status = 0 AND exception_status = 0 "
            + "AND created_at > #{unpaidDeadline} </if>"
            + "<if test=\"tabMode == 'afterSale'\"> AND (biz_status IN (1,2,3) OR exception_status = 1) </if>"
            + "<if test=\"tabMode == 'other'\"> AND biz_status = 0 AND exception_status = 0 "
            + "AND (status NOT IN (1,2,3,4,5,10) "
            + "OR (status = 1 AND pay_status = 0 AND auth_account_id = #{accountId} "
            + "AND created_at &lt;= #{unpaidDeadline})) </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (waybill_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR receiver_name LIKE CONCAT('%', #{keyword}, '%') "
            + " OR receiver_phone LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test='statuses != null and statuses.size() > 0'>"
            + " AND status IN "
            + "<foreach collection='statuses' item='status' open='(' separator=',' close=')'>#{status}</foreach>"
            + "</if>"
            + "<if test='payStatuses != null and payStatuses.size() > 0'>"
            + " AND pay_status IN "
            + "<foreach collection='payStatuses' item='payStatus' open='(' separator=',' close=')'>#{payStatus}</foreach>"
            + "</if>"
            + " ORDER BY created_at DESC, waybill_id DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<WaybillRow> listByAccountOrReceiver(@Param("accountId") String accountId,
                                             @Param("phone") String phone,
                                             @Param("statuses") List<Integer> statuses,
                                             @Param("payStatuses") List<Integer> payStatuses,
                                             @Param("tabMode") String tabMode,
                                             @Param("ownerOnly") boolean ownerOnly,
                                             @Param("sentOnly") boolean sentOnly,
                                             @Param("receivedOnly") boolean receivedOnly,
                                             @Param("keyword") String keyword,
                                             @Param("unpaidDeadline") java.time.LocalDateTime unpaidDeadline,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /** 本站已入站、尚未到终点的运单，供交接单生成清单。 */
    @Select("SELECT w.* FROM waybill w WHERE w.status = 10 AND w.current_site_id = #{siteId} "
            + "AND w.biz_status = 0 AND w.exception_status = 0 "
            + "AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "WHERE a.adcode = w.receiver_adcode AND a.logistics_site_id = w.current_site_id) "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listInboundBySite(@Param("siteId") String siteId);

    /** 本站待退回：已入站且处于退回中，且尚未到达寄件网点；按寄件 adcode 路由。 */
    @Select("SELECT w.* FROM waybill w WHERE w.status = 10 AND w.biz_status = 2 "
            + "AND w.current_site_id = #{siteId} "
            + "AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "WHERE a.adcode = w.sender_adcode AND a.logistics_site_id = w.current_site_id) "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listReturningBySite(@Param("siteId") String siteId);

    /** 本站待退回签收：退回运单已到达寄件网点。 */
    @Select("SELECT w.* FROM waybill w WHERE w.status = 10 AND w.biz_status = 2 "
            + "AND w.current_site_id = #{siteId} "
            + "AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "WHERE a.adcode = w.sender_adcode AND a.logistics_site_id = w.current_site_id) "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listReturnSignBySite(@Param("siteId") String siteId);

    /** 本站待派送：已入站且收件 adcode 由本站覆盖。 */
    @Select("SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.receiver_adcode "
            + "WHERE w.status = 10 AND w.current_site_id = #{siteId} "
            + "AND w.biz_status = 0 AND w.exception_status = 0 "
            + "AND a.logistics_site_id = #{siteId} "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listDeliveryBySite(@Param("siteId") String siteId);

    @Select("SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.receiver_adcode "
            + "WHERE w.status IN (10, 4) AND w.current_site_id = #{siteId} "
            + "AND w.biz_status = 0 AND w.exception_status = 0 "
            + "AND a.logistics_site_id = #{siteId} "
            + "ORDER BY w.status DESC, w.created_at ASC, w.waybill_id ASC "
            + "LIMIT #{limit} OFFSET #{offset}")
    List<WaybillRow> listDeliveryBySitePaged(@Param("siteId") String siteId,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /** 员工揽收工作台：按寄件 adcode 归属网点查询待揽收且无需补款的运单。 */
    @Select("<script>SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.sender_adcode "
            + "WHERE w.status = 1 AND w.pay_status IN (1, 2) "
            + "AND w.biz_status = 0 AND w.exception_status = 0 "
            + "AND a.logistics_site_id = #{siteId} "
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (w.waybill_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR w.receiver_name LIKE CONCAT('%', #{keyword}, '%') "
            + " OR w.receiver_phone LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + " ORDER BY w.created_at ASC, w.waybill_id ASC "
            + " LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<WaybillRow> listPickupBySite(@Param("siteId") String siteId,
                                      @Param("keyword") String keyword,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.sender_adcode "
            + "WHERE w.status = 1 AND w.pay_status IN (1, 2) "
            + "AND w.biz_status = 0 AND w.exception_status = 0 "
            + "AND a.logistics_site_id = #{siteId}")
    int countPickupBySite(@Param("siteId") String siteId);

    @Select("SELECT COUNT(*) FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.sender_adcode "
            + "WHERE w.status = 10 AND w.biz_status = 2 "
            + "AND w.current_site_id = #{siteId} "
            + "AND a.logistics_site_id = #{siteId}")
    int countReturnSignBySite(@Param("siteId") String siteId);
}
