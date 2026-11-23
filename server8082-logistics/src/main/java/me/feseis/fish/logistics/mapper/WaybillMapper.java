package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WaybillRow;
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
            + "item_name, item_category_id, item_weight, declared_value, "
            + "freight_amount, insured_fee, total_amount, price_rule_id, insurance_rule_id, pay_method, pay_status, status, remark) VALUES ("
            + "#{waybillId}, #{waybillNo}, #{authAccountId}, "
            + "#{senderName}, #{senderPhone}, #{senderProvince}, #{senderCity}, #{senderDistrict}, #{senderDetailAddr}, "
            + "#{senderAdcode}, #{senderPoiId}, #{senderPoiName}, #{senderLng}, #{senderLat}, "
            + "#{receiverName}, #{receiverPhone}, #{receiverProvince}, #{receiverCity}, #{receiverDistrict}, #{receiverDetailAddr}, "
            + "#{receiverAdcode}, #{receiverPoiId}, #{receiverPoiName}, #{receiverLng}, #{receiverLat}, "
            + "#{itemName}, #{itemCategoryId}, #{itemWeight}, #{declaredValue}, "
            + "#{freightAmount}, #{insuredFee}, #{totalAmount}, #{priceRuleId}, #{insuranceRuleId}, #{payMethod}, #{payStatus}, #{status}, #{remark})")
    void insert(WaybillRow row);

    /** 支付成功回写。条件更新保证重复投递只生效一次。 */
    @Update("UPDATE waybill SET pay_status = 1 WHERE waybill_id = #{waybillId} AND pay_status = 0")
    int markPaid(@Param("waybillId") String waybillId);

    /** 支付成功后写入发货码。只在为空时写，重复投递不换码。 */
    @Update("UPDATE waybill SET pickup_code = #{pickupCode} "
            + "WHERE waybill_id = #{waybillId} AND pickup_code IS NULL")
    int updatePickupCode(@Param("waybillId") String waybillId,
                         @Param("pickupCode") String pickupCode);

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

    @Update("UPDATE waybill SET status = #{target} WHERE waybill_id = #{waybillId} AND status = #{expected}")
    int updateStatus(@Param("waybillId") String waybillId,
                     @Param("expected") int expected,
                     @Param("target") int target);

    @Update("UPDATE waybill SET status = 2, picked_at = #{pickedAt}, current_site_id = #{siteId} "
            + "WHERE waybill_id = #{waybillId} AND status = 1 AND current_site_id IS NULL")
    int markPicked(@Param("waybillId") String waybillId,
                   @Param("siteId") String siteId,
                   @Param("pickedAt") java.time.LocalDateTime pickedAt);

    @Update("UPDATE waybill SET current_site_id = #{siteId} WHERE waybill_id = #{waybillId}")
    int updateCurrentSite(@Param("waybillId") String waybillId,
                          @Param("siteId") String siteId);

    @Update("UPDATE waybill SET status = 5, delivered_at = #{deliveredAt}, "
            + "sign_type = #{signType}, sign_name = #{signName}, sign_phone = #{signPhone} "
            + "WHERE waybill_id = #{waybillId} AND status = #{expected}")
    int markDelivered(@Param("waybillId") String waybillId,
                      @Param("expected") int expected,
                      @Param("signType") int signType,
                      @Param("signName") String signName,
                      @Param("signPhone") String signPhone,
                      @Param("deliveredAt") java.time.LocalDateTime deliveredAt);

    @Select("<script>"
            + "SELECT * FROM waybill WHERE (auth_account_id = #{accountId} OR receiver_phone = #{phone}) "
            + "<if test='ownerOnly'> AND auth_account_id = #{accountId} </if>"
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
                                             @Param("ownerOnly") boolean ownerOnly,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /** 本站已入站、尚未到终点的运单，供交接单生成清单。 */
    @Select("SELECT w.* FROM waybill w WHERE w.status = 10 AND w.current_site_id = #{siteId} "
            + "AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "WHERE a.adcode = w.receiver_adcode AND a.logistics_site_id = w.current_site_id) "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listInboundBySite(@Param("siteId") String siteId);

    /** 本站待派送：已入站且收件 adcode 由本站覆盖。 */
    @Select("SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.receiver_adcode "
            + "WHERE w.status = 10 AND w.current_site_id = #{siteId} "
            + "AND a.logistics_site_id = #{siteId} "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC")
    List<WaybillRow> listDeliveryBySite(@Param("siteId") String siteId);

    @Select("SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.receiver_adcode "
            + "WHERE w.status IN (10, 4) AND w.current_site_id = #{siteId} "
            + "AND a.logistics_site_id = #{siteId} "
            + "ORDER BY w.status DESC, w.created_at ASC, w.waybill_id ASC "
            + "LIMIT #{limit} OFFSET #{offset}")
    List<WaybillRow> listDeliveryBySitePaged(@Param("siteId") String siteId,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /** 员工揽收工作台：按寄件 adcode 归属网点查询待揽收且无需补款的运单。 */
    @Select("SELECT w.* FROM waybill w "
            + "JOIN logistics_site_area a ON a.adcode = w.sender_adcode "
            + "WHERE w.status = 1 AND w.pay_status IN (1, 2) "
            + "AND a.logistics_site_id = #{siteId} "
            + "ORDER BY w.created_at ASC, w.waybill_id ASC "
            + "LIMIT #{limit} OFFSET #{offset}")
    List<WaybillRow> listPickupBySite(@Param("siteId") String siteId,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);
}
