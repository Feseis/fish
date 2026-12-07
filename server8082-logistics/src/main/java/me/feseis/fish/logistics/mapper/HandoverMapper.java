package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.HandoverItemRow;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import me.feseis.fish.logistics.mapper.model.StaffHandoverRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface HandoverMapper {

    @Insert("INSERT INTO handover (handover_id, handover_no, transport_line_id, direction, "
            + "from_site_id, to_site_id, vehicle_id, vehicle_plate, driver_staff_id, driver_name, "
            + "operator_name, departed_at, arrived_at, status) VALUES ("
            + "#{handoverId}, #{handoverNo}, #{transportLineId}, #{direction}, "
            + "#{fromSiteId}, #{toSiteId}, #{vehicleId}, #{vehiclePlate}, #{driverStaffId}, #{driverName}, "
            + "#{operatorName}, #{departedAt}, #{arrivedAt}, #{status})")
    void insert(HandoverRow row);

    @Select("SELECT * FROM handover WHERE handover_id = #{handoverId}")
    Optional<HandoverRow> findById(@Param("handoverId") String handoverId);

    @Select("SELECT * FROM handover WHERE handover_id = #{handoverId} FOR UPDATE")
    Optional<HandoverRow> findByIdForUpdate(@Param("handoverId") String handoverId);

    @Update("UPDATE handover SET status = 1, departed_at = #{departedAt} "
            + "WHERE handover_id = #{handoverId} AND status = 0")
    int markDeparted(@Param("handoverId") String handoverId,
                     @Param("departedAt") LocalDateTime departedAt);

    @Update("UPDATE handover SET status = 2, arrived_at = #{arrivedAt} "
            + "WHERE handover_id = #{handoverId} AND status = 1")
    int markArrived(@Param("handoverId") String handoverId,
                    @Param("arrivedAt") LocalDateTime arrivedAt);

    /** 管理端作废：仅待发交接单可置为已作废。 */
    @Update("UPDATE handover SET status = 3 "
            + "WHERE handover_id = #{handoverId} AND status = 0")
    int markVoided(@Param("handoverId") String handoverId);

    @Insert("INSERT INTO handover_item (handover_item_id, handover_id, waybill_id, loaded_at) "
            + "VALUES (#{handoverItemId}, #{handoverId}, #{waybillId}, #{loadedAt})")
    void insertItem(@Param("handoverItemId") String handoverItemId,
                    @Param("handoverId") String handoverId,
                    @Param("waybillId") String waybillId,
                    @Param("loadedAt") LocalDateTime loadedAt);

    @Select("SELECT waybill_id FROM handover_item WHERE handover_id = #{handoverId} ORDER BY loaded_at ASC")
    List<String> listItemWaybillIds(@Param("handoverId") String handoverId);

    @Select("SELECT hi.handover_item_id, hi.handover_id, hi.waybill_id, w.waybill_no, hi.loaded_at "
            + "FROM handover_item hi JOIN waybill w ON w.waybill_id = hi.waybill_id "
            + "WHERE hi.handover_id = #{handoverId} ORDER BY w.waybill_no ASC")
    List<HandoverItemRow> listItems(@Param("handoverId") String handoverId);

    @Select("SELECT handover_item_id, handover_id, waybill_id, loaded_at "
            + "FROM handover_item WHERE handover_id = #{handoverId} AND waybill_id = #{waybillId}")
    Optional<HandoverItemRow> findItem(@Param("handoverId") String handoverId,
                                       @Param("waybillId") String waybillId);

    @Update("UPDATE handover_item SET loaded_at = #{loadedAt} "
            + "WHERE handover_id = #{handoverId} AND waybill_id = #{waybillId} AND loaded_at IS NULL")
    int markItemLoaded(@Param("handoverId") String handoverId,
                       @Param("waybillId") String waybillId,
                       @Param("loadedAt") LocalDateTime loadedAt);

    @Select("SELECT COUNT(*) FROM handover_item WHERE handover_id = #{handoverId} AND loaded_at IS NULL")
    int countUnloadedItems(@Param("handoverId") String handoverId);

    @Select("SELECT COUNT(*) FROM handover_item WHERE handover_id = #{handoverId} AND loaded_at IS NOT NULL")
    int countLoadedItems(@Param("handoverId") String handoverId);

    /** 运单是否已被未完成的交接单占用，防止同一票重复进入两张清单。 */
    @Select("SELECT COUNT(*) FROM handover_item hi JOIN handover h ON h.handover_id = hi.handover_id "
            + "WHERE hi.waybill_id = #{waybillId} AND h.status IN (0, 1)")
    int countActiveItem(@Param("waybillId") String waybillId);

    /** 运单已装车且所在交接单未到达；此时包裹不在网点，不能再次入站。 */
    @Select("SELECT COUNT(*) FROM handover_item hi JOIN handover h ON h.handover_id = hi.handover_id "
            + "WHERE hi.waybill_id = #{waybillId} AND hi.loaded_at IS NOT NULL AND h.status IN (0, 1)")
    int countLoadedActiveItem(@Param("waybillId") String waybillId);

    @Select("SELECT COUNT(*) FROM handover WHERE driver_staff_id = #{staffId} AND status IN (0, 1)")
    int countActiveByDriver(@Param("staffId") String staffId);

    @Select("SELECT COUNT(*) FROM handover WHERE vehicle_id = #{vehicleId} AND status IN (0, 1)")
    int countActiveByVehicle(@Param("vehicleId") String vehicleId);

    @Select("SELECT hi.handover_item_id, hi.handover_id, h.handover_no, hi.waybill_id, hi.loaded_at "
            + "FROM handover_item hi JOIN handover h ON h.handover_id = hi.handover_id "
            + "WHERE hi.waybill_id = #{waybillId} AND h.status IN (0, 1) "
            + "ORDER BY hi.handover_item_id LIMIT 1")
    Optional<HandoverItemRow> findActiveItem(@Param("waybillId") String waybillId);

    /**
     * 封单锁内复查：当前读，绕过 RR 快照，避免并发建单把同一运单写进两张单。
     */
    @Select("SELECT hi.handover_item_id, hi.handover_id, h.handover_no, hi.waybill_id, hi.loaded_at "
            + "FROM handover_item hi JOIN handover h ON h.handover_id = hi.handover_id "
            + "WHERE hi.waybill_id = #{waybillId} AND h.status IN (0, 1) "
            + "ORDER BY hi.handover_item_id LIMIT 1 FOR UPDATE")
    Optional<HandoverItemRow> findActiveItemForUpdate(@Param("waybillId") String waybillId);

    @Select("<script>SELECT h.handover_id, h.handover_no, l.line_code, "
            + "h.from_site_id, fs.site_name AS from_site_name, "
            + "h.to_site_id, ts.site_name AS to_site_name, h.status, h.direction, "
            + "COALESCE(h.vehicle_plate, v.plate_no) AS vehicle_plate, "
            + "h.driver_name, h.departed_at, h.arrived_at, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id) AS total_items, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id "
            + " AND hi.loaded_at IS NOT NULL) AS loaded_items "
            + "FROM handover h "
            + "JOIN transport_line l ON l.transport_line_id = h.transport_line_id "
            + "JOIN logistics_site fs ON fs.logistics_site_id = h.from_site_id "
            + "JOIN logistics_site ts ON ts.logistics_site_id = h.to_site_id "
            + "LEFT JOIN vehicle v ON v.vehicle_id = h.vehicle_id "
            + "WHERE h.driver_staff_id = #{staffId} "
            + "<if test=\"scope == 'history'\"> AND h.status IN (2, 3) </if>"
            + "<if test=\"scope != 'history'\"> AND h.status IN (0, 1) </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (h.handover_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR l.line_code LIKE CONCAT('%', #{keyword}, '%') "
            + " OR fs.site_name LIKE CONCAT('%', #{keyword}, '%') "
            + " OR ts.site_name LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "<if test=\"scope == 'history'\"> ORDER BY COALESCE(h.arrived_at, h.created_at) DESC </if>"
            + "<if test=\"scope != 'history'\"> ORDER BY h.created_at DESC </if>"
            + " LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<StaffHandoverRow> listByDriver(@Param("staffId") String staffId,
                                        @Param("scope") String scope,
                                        @Param("keyword") String keyword,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    @Select("SELECT h.handover_id, h.handover_no, l.line_code, "
            + "h.from_site_id, fs.site_name AS from_site_name, "
            + "h.to_site_id, ts.site_name AS to_site_name, h.status, h.direction, "
            + "COALESCE(h.vehicle_plate, v.plate_no) AS vehicle_plate, "
            + "h.driver_name, h.departed_at, h.arrived_at, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id) AS total_items, "
            + "(SELECT COUNT(*) FROM handover_item hi WHERE hi.handover_id = h.handover_id "
            + " AND hi.loaded_at IS NOT NULL) AS loaded_items "
            + "FROM handover h "
            + "JOIN transport_line l ON l.transport_line_id = h.transport_line_id "
            + "JOIN logistics_site fs ON fs.logistics_site_id = h.from_site_id "
            + "JOIN logistics_site ts ON ts.logistics_site_id = h.to_site_id "
            + "LEFT JOIN vehicle v ON v.vehicle_id = h.vehicle_id "
            + "WHERE h.handover_id = #{handoverId} AND h.driver_staff_id = #{staffId}")
    Optional<StaffHandoverRow> findByDriver(@Param("handoverId") String handoverId,
                                            @Param("staffId") String staffId);

    /**
     * 运单当前负责司机的手机号：优先进行中交接单，其次最近一张已到达交接单。
     */
    @Select("SELECT s.staff_phone "
            + "FROM handover_item hi "
            + "JOIN handover h ON h.handover_id = hi.handover_id "
            + "JOIN logistics_staff s ON s.logistics_staff_id = h.driver_staff_id "
            + "WHERE hi.waybill_id = #{waybillId} "
            + "ORDER BY (h.status IN (0, 1)) DESC, h.created_at DESC "
            + "LIMIT 1")
    Optional<String> findHandlerPhone(@Param("waybillId") String waybillId);
}
