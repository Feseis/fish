package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.VehicleLocationRow;
import me.feseis.fish.logistics.mapper.model.VehicleOptionRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface VehicleMapper {

    @Select("SELECT v.vehicle_id, v.plate_no, v.vehicle_type, v.load_weight, "
            + "v.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "v.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name "
            + "FROM vehicle v "
            + "JOIN logistics_site hs ON hs.logistics_site_id = v.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id "
            + "WHERE v.status = 1 "
            + "AND NOT EXISTS (SELECT 1 FROM handover h WHERE h.vehicle_id = v.vehicle_id "
            + " AND h.status IN (0, 1)) "
            + "ORDER BY cs.site_code, v.plate_no")
    List<VehicleOptionRow> listAvailable();

    @Select("SELECT v.vehicle_id, v.plate_no, v.vehicle_type, v.load_weight, "
            + "v.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "v.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name "
            + "FROM vehicle v "
            + "JOIN logistics_site hs ON hs.logistics_site_id = v.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id "
            + "WHERE v.vehicle_id = #{vehicleId} AND v.status = 1")
    Optional<VehicleOptionRow> findAvailableById(@Param("vehicleId") String vehicleId);

    /** 占用校验前锁定车辆行，串行化同一车辆的并发建单。 */
    @Select("SELECT vehicle_id, plate_no, vehicle_type, load_weight, "
            + "logistics_site_id AS site_id, current_site_id "
            + "FROM vehicle WHERE vehicle_id = #{vehicleId} AND status = 1 FOR UPDATE")
    Optional<VehicleOptionRow> findAvailableByIdForUpdate(@Param("vehicleId") String vehicleId);

    @Update("UPDATE vehicle SET current_site_id = #{siteId} WHERE vehicle_id = #{vehicleId}")
    int updateCurrentSite(@Param("vehicleId") String vehicleId,
                          @Param("siteId") String siteId);

    /** 工作台复位预览：全部车辆，带归属/当前位置与占用标记。 */
    @Select("SELECT v.vehicle_id, v.plate_no, v.vehicle_type, v.status, "
            + "v.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "v.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name, "
            + "EXISTS (SELECT 1 FROM handover h WHERE h.vehicle_id = v.vehicle_id "
            + " AND h.status IN (0, 1)) AS occupied "
            + "FROM vehicle v "
            + "JOIN logistics_site hs ON hs.logistics_site_id = v.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id "
            + "ORDER BY v.plate_no")
    List<VehicleLocationRow> listAllWithLocation();

    /** 把未被未完成交接单占用的车辆复位回归属网点。 */
    @Update("UPDATE vehicle v SET v.current_site_id = v.logistics_site_id "
            + "WHERE (v.current_site_id IS NULL OR v.current_site_id <> v.logistics_site_id) "
            + "AND NOT EXISTS (SELECT 1 FROM handover h "
            + " WHERE h.vehicle_id = v.vehicle_id AND h.status IN (0, 1))")
    int resetIdleCurrentSite();

    /** 到达后定向复位本单车辆回归属网点；仍被其他未完成交接单占用时跳过。 */
    @Update("UPDATE vehicle v SET v.current_site_id = v.logistics_site_id "
            + "WHERE v.vehicle_id = #{vehicleId} "
            + "AND (v.current_site_id IS NULL OR v.current_site_id <> v.logistics_site_id) "
            + "AND NOT EXISTS (SELECT 1 FROM handover h "
            + " WHERE h.vehicle_id = v.vehicle_id AND h.status IN (0, 1))")
    int resetCurrentSiteIfIdle(@Param("vehicleId") String vehicleId);
}
