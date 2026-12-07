package me.feseis.fish.logistics.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.logistics.mapper.model.WorkbenchHandoverRow;
import me.feseis.fish.logistics.mapper.model.WorkbenchSiteSummaryRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 工作台管理端只读查询：概览统计与交接单列表。
 */
public interface WorkbenchQueryMapper {

    @Select("<script>SELECT COUNT(*) FROM waybill_trace "
            + "WHERE trace_action_id = #{actionId} AND occurred_at &gt;= #{from}"
            + "<if test=\"siteId != null\"> AND logistics_site_id = #{siteId}</if>"
            + "</script>")
    long countTrace(@Param("actionId") int actionId, @Param("from") LocalDateTime from,
                    @Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM handover WHERE departed_at &gt;= #{from}"
            + "<if test=\"siteId != null\"> AND from_site_id = #{siteId}</if>"
            + "</script>")
    long countDeparted(@Param("from") LocalDateTime from, @Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM handover WHERE status = #{status}"
            + "<if test=\"siteId != null\"> AND from_site_id = #{siteId}</if>"
            + "</script>")
    long countHandoverByStatus(@Param("status") int status, @Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill w "
            + "WHERE w.status = 10 "
            + "AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.receiver_adcode "
            + "     AND a.logistics_site_id = w.current_site_id)) "
            + " OR (w.biz_status = 2 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.sender_adcode "
            + "     AND a.logistics_site_id = w.current_site_id))) "
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countStored(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill w "
            + "WHERE w.status = 10 "
            + "AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.receiver_adcode "
            + "     AND a.logistics_site_id = w.current_site_id)) "
            + " OR (w.biz_status = 2 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.sender_adcode "
            + "     AND a.logistics_site_id = w.current_site_id))) "
            + "AND NOT EXISTS (SELECT 1 FROM handover_item hi "
            + "  JOIN handover h ON h.handover_id = hi.handover_id "
            + "  WHERE hi.waybill_id = w.waybill_id AND h.status IN (0, 1)) "
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countPendingHandoverWaybills(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill w "
            + "WHERE w.status = 10 "
            + "AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.receiver_adcode "
            + "     AND a.logistics_site_id = w.current_site_id)) "
            + " OR (w.biz_status = 2 "
            + "  AND NOT EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.sender_adcode "
            + "     AND a.logistics_site_id = w.current_site_id))) "
            + "AND EXISTS (SELECT 1 FROM handover_item hi "
            + "  JOIN handover h ON h.handover_id = hi.handover_id "
            + "  WHERE hi.waybill_id = w.waybill_id AND h.status IN (0, 1)) "
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countSealedHandoverWaybills(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill w "
            + "WHERE w.status = 10 AND w.exception_status = 0 "
            + "AND ((w.biz_status = 0 AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "  WHERE a.adcode = w.receiver_adcode AND a.logistics_site_id = w.current_site_id)) "
            + " OR (w.biz_status = 2 AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "  WHERE a.adcode = w.sender_adcode AND a.logistics_site_id = w.current_site_id))) "
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countDelivery(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill w "
            + "WHERE w.status = 10 AND w.biz_status = 2 "
            + "AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "  WHERE a.adcode = w.sender_adcode AND a.logistics_site_id = w.current_site_id)"
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countReturnSign(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill WHERE exception_status = 1"
            + "<if test=\"siteId != null\"> AND current_site_id = #{siteId}</if>"
            + "</script>")
    long countException(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM claim c "
            + "JOIN waybill w ON w.waybill_id = c.waybill_id WHERE c.status = 0"
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countClaimPending(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM claim c "
            + "JOIN waybill w ON w.waybill_id = c.waybill_id WHERE c.status = 1"
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countClaimWaitPayout(@Param("siteId") String siteId);

    @Select("<script>SELECT COALESCE(SUM(c.approved_amount), 0) FROM claim c "
            + "JOIN waybill w ON w.waybill_id = c.waybill_id WHERE c.status = 2"
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    BigDecimal sumClaimPaid(@Param("siteId") String siteId);

    @Select("<script>SELECT COUNT(*) FROM waybill_insurance i "
            + "JOIN waybill w ON w.waybill_id = i.waybill_id WHERE i.status = 1"
            + "<if test=\"siteId != null\"> AND w.current_site_id = #{siteId}</if>"
            + "</script>")
    long countActiveInsurance(@Param("siteId") String siteId);

    @Select("SELECT s.logistics_site_id AS siteId, s.site_code AS siteCode, s.site_name AS siteName, "
            + "(SELECT COUNT(*) FROM waybill w WHERE w.status = 10 "
            + "  AND w.current_site_id = s.logistics_site_id "
            + "  AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.receiver_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id)) "
            + "    OR (w.biz_status = 2 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.sender_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id)))) AS storedCount, "
            + "(SELECT COUNT(*) FROM waybill w WHERE w.status = 10 "
            + "  AND w.current_site_id = s.logistics_site_id "
            + "  AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.receiver_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id)) "
            + "    OR (w.biz_status = 2 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.sender_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id))) "
            + "  AND NOT EXISTS (SELECT 1 FROM handover_item hi "
            + "    JOIN handover h ON h.handover_id = hi.handover_id "
            + "    WHERE hi.waybill_id = w.waybill_id AND h.status IN (0, 1))) AS pendingCount, "
            + "(SELECT COUNT(*) FROM waybill w WHERE w.status = 10 "
            + "  AND w.current_site_id = s.logistics_site_id "
            + "  AND ((w.biz_status = 0 AND w.exception_status = 0 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.receiver_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id)) "
            + "    OR (w.biz_status = 2 "
            + "        AND NOT EXISTS (SELECT 1 FROM logistics_site_area a2 "
            + "          WHERE a2.adcode = w.sender_adcode "
            + "            AND a2.logistics_site_id = w.current_site_id))) "
            + "  AND EXISTS (SELECT 1 FROM handover_item hi "
            + "    JOIN handover h ON h.handover_id = hi.handover_id "
            + "    WHERE hi.waybill_id = w.waybill_id AND h.status IN (0, 1))) AS sealedCount, "
            + "(SELECT COUNT(*) FROM waybill w "
            + "  WHERE w.status = 10 AND w.current_site_id = s.logistics_site_id "
            + "  AND w.exception_status = 0 "
            + "  AND ((w.biz_status = 0 AND EXISTS (SELECT 1 FROM logistics_site_area a4 "
            + "        WHERE a4.adcode = w.receiver_adcode "
            + "          AND a4.logistics_site_id = s.logistics_site_id)) "
            + "    OR (w.biz_status = 2 AND EXISTS (SELECT 1 FROM logistics_site_area a4 "
            + "        WHERE a4.adcode = w.sender_adcode "
            + "          AND a4.logistics_site_id = s.logistics_site_id)))) AS deliveryCount, "
            + "(SELECT COUNT(*) FROM waybill w WHERE w.status = 10 AND w.biz_status = 2 "
            + "  AND w.current_site_id = s.logistics_site_id "
            + "  AND EXISTS (SELECT 1 FROM logistics_site_area a3 "
            + "    WHERE a3.adcode = w.sender_adcode "
            + "      AND a3.logistics_site_id = w.current_site_id)) AS returnSignCount, "
            + "(SELECT COUNT(*) FROM handover h "
            + "  WHERE h.from_site_id = s.logistics_site_id AND h.status = 0) AS pendingHandoverCount, "
            + "(SELECT COUNT(*) FROM handover h "
            + "  WHERE h.from_site_id = s.logistics_site_id AND h.status = 1) AS transitHandoverCount "
            + "FROM logistics_site s WHERE s.enabled = 1 ORDER BY s.site_code")
    List<WorkbenchSiteSummaryRow> listSiteSummaries();

    @Select("<script>"
            + "SELECT h.handover_id AS handoverId, h.handover_no AS handoverNo, l.line_code AS lineCode, "
            + "h.direction AS direction, "
            + "h.from_site_id AS fromSiteId, fs.site_code AS fromSiteCode, fs.site_name AS fromSiteName, "
            + "h.to_site_id AS toSiteId, ts.site_code AS toSiteCode, ts.site_name AS toSiteName, "
            + "COALESCE(h.vehicle_plate, v.plate_no) AS vehiclePlate, h.driver_name AS driverName, "
            + "h.driver_staff_id AS driverStaffId, st.staff_no AS driverStaffNo, "
            + "st.staff_phone AS driverPhone, ds.site_code AS driverSiteCode, "
            + "ds.site_name AS driverSiteName, cs.site_code AS driverCurrentSiteCode, "
            + "cs.site_name AS driverCurrentSiteName, "
            + "h.status AS status, l.transit_hours AS transitHours, "
            + "h.created_at AS createdAt, h.departed_at AS departedAt, h.arrived_at AS arrivedAt, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id) AS totalItems, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id "
            + " AND hi.loaded_at IS NOT NULL) AS loadedItems "
            + "FROM handover h "
            + "JOIN transport_line l ON l.transport_line_id = h.transport_line_id "
            + "JOIN logistics_site fs ON fs.logistics_site_id = h.from_site_id "
            + "JOIN logistics_site ts ON ts.logistics_site_id = h.to_site_id "
            + "LEFT JOIN vehicle v ON v.vehicle_id = h.vehicle_id "
            + "LEFT JOIN logistics_staff st ON st.logistics_staff_id = h.driver_staff_id "
            + "LEFT JOIN logistics_site ds ON ds.logistics_site_id = st.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id "
            + "<where>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND fs.site_code = #{siteCode}</if>"
            + "<if test=\"status != null\"> AND h.status = #{status}</if>"
            + "<if test=\"direction != null\"> AND h.direction = #{direction}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (h.handover_no LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR h.driver_name LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR COALESCE(h.vehicle_plate, v.plate_no) LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test=\"from != null\"> AND h.created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND h.created_at &lt; #{to}</if>"
            + "</where>"
            + " ORDER BY h.created_at DESC, h.handover_no DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<WorkbenchHandoverRow> listHandovers(@Param("siteCode") String siteCode,
                                             @Param("status") Integer status,
                                             @Param("direction") Integer direction,
                                             @Param("keyword") String keyword,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    @Select("<script>"
            + "SELECT COUNT(*) FROM handover h "
            + "JOIN transport_line l ON l.transport_line_id = h.transport_line_id "
            + "JOIN logistics_site fs ON fs.logistics_site_id = h.from_site_id "
            + "LEFT JOIN vehicle v ON v.vehicle_id = h.vehicle_id "
            + "<where>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND fs.site_code = #{siteCode}</if>"
            + "<if test=\"status != null\"> AND h.status = #{status}</if>"
            + "<if test=\"direction != null\"> AND h.direction = #{direction}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (h.handover_no LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR h.driver_name LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR COALESCE(h.vehicle_plate, v.plate_no) LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test=\"from != null\"> AND h.created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND h.created_at &lt; #{to}</if>"
            + "</where>"
            + "</script>")
    long countHandovers(@Param("siteCode") String siteCode,
                        @Param("status") Integer status,
                        @Param("direction") Integer direction,
                        @Param("keyword") String keyword,
                        @Param("from") LocalDateTime from,
                        @Param("to") LocalDateTime to);

    @Select("SELECT h.handover_id AS handoverId, h.handover_no AS handoverNo, l.line_code AS lineCode, "
            + "h.direction AS direction, "
            + "h.from_site_id AS fromSiteId, fs.site_code AS fromSiteCode, fs.site_name AS fromSiteName, "
            + "h.to_site_id AS toSiteId, ts.site_code AS toSiteCode, ts.site_name AS toSiteName, "
            + "COALESCE(h.vehicle_plate, v.plate_no) AS vehiclePlate, h.driver_name AS driverName, "
            + "h.driver_staff_id AS driverStaffId, st.staff_no AS driverStaffNo, "
            + "st.staff_phone AS driverPhone, ds.site_code AS driverSiteCode, "
            + "ds.site_name AS driverSiteName, cs.site_code AS driverCurrentSiteCode, "
            + "cs.site_name AS driverCurrentSiteName, "
            + "h.status AS status, l.transit_hours AS transitHours, "
            + "h.created_at AS createdAt, h.departed_at AS departedAt, h.arrived_at AS arrivedAt, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id) AS totalItems, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id "
            + " AND hi.loaded_at IS NOT NULL) AS loadedItems "
            + "FROM handover h "
            + "JOIN transport_line l ON l.transport_line_id = h.transport_line_id "
            + "JOIN logistics_site fs ON fs.logistics_site_id = h.from_site_id "
            + "JOIN logistics_site ts ON ts.logistics_site_id = h.to_site_id "
            + "LEFT JOIN vehicle v ON v.vehicle_id = h.vehicle_id "
            + "LEFT JOIN logistics_staff st ON st.logistics_staff_id = h.driver_staff_id "
            + "LEFT JOIN logistics_site ds ON ds.logistics_site_id = st.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id "
            + "WHERE h.handover_id = #{handoverId}")
    WorkbenchHandoverRow findHandover(@Param("handoverId") String handoverId);
}
