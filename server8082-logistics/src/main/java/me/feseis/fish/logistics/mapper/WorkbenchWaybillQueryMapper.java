package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.logistics.mapper.model.WorkbenchWaybillRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 管理端运单监管只读查询。
 */
public interface WorkbenchWaybillQueryMapper {

    @Select("<script>"
            + "SELECT w.waybill_id AS waybillId, w.waybill_no AS waybillNo, "
            + "w.sender_name AS senderName, w.sender_phone AS senderPhone, "
            + "w.receiver_name AS receiverName, w.receiver_phone AS receiverPhone, "
            + "w.receiver_city AS receiverCity, w.receiver_district AS receiverDistrict, "
            + "w.status AS status, w.biz_status AS bizStatus, w.exception_status AS exceptionStatus, "
            + "w.pay_status AS payStatus, "
            + "s.site_code AS currentSiteCode, s.site_name AS currentSiteName, "
            + "w.total_amount AS totalAmount, w.created_at AS createdAt "
            + "FROM waybill w "
            + "LEFT JOIN logistics_site s ON s.logistics_site_id = w.current_site_id "
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (w.waybill_no LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR w.sender_phone LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR w.receiver_phone LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test=\"status != null\"> AND w.status = #{status}</if>"
            + "<if test=\"bizStatus != null\"> AND w.biz_status = #{bizStatus}</if>"
            + "<if test=\"payStatus != null\"> AND w.pay_status = #{payStatus}</if>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND s.site_code = #{siteCode}</if>"
            + "<if test=\"from != null\"> AND w.created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND w.created_at &lt; #{to}</if>"
            + "</where>"
            + " ORDER BY w.created_at DESC, w.waybill_id DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<WorkbenchWaybillRow> listWaybills(@Param("keyword") String keyword,
                                           @Param("status") Integer status,
                                           @Param("bizStatus") Integer bizStatus,
                                           @Param("payStatus") Integer payStatus,
                                           @Param("siteCode") String siteCode,
                                           @Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to,
                                           @Param("offset") int offset,
                                           @Param("limit") int limit);

    @Select("<script>"
            + "SELECT COUNT(*) FROM waybill w "
            + "LEFT JOIN logistics_site s ON s.logistics_site_id = w.current_site_id "
            + "<where>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (w.waybill_no LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR w.sender_phone LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR w.receiver_phone LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test=\"status != null\"> AND w.status = #{status}</if>"
            + "<if test=\"bizStatus != null\"> AND w.biz_status = #{bizStatus}</if>"
            + "<if test=\"payStatus != null\"> AND w.pay_status = #{payStatus}</if>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND s.site_code = #{siteCode}</if>"
            + "<if test=\"from != null\"> AND w.created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND w.created_at &lt; #{to}</if>"
            + "</where>"
            + "</script>")
    long countWaybills(@Param("keyword") String keyword,
                       @Param("status") Integer status,
                       @Param("bizStatus") Integer bizStatus,
                       @Param("payStatus") Integer payStatus,
                       @Param("siteCode") String siteCode,
                       @Param("from") LocalDateTime from,
                       @Param("to") LocalDateTime to);
}
