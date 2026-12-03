package me.feseis.fish.logistics.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WorkbenchVehicleAdminRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理端车辆列表与增改。停用不删行。
 */
public interface WorkbenchVehicleAdminMapper {

    String COLUMNS = "v.vehicle_id AS vehicleId, v.plate_no AS plateNo, "
            + "v.vehicle_type AS vehicleType, v.load_weight AS loadWeight, "
            + "v.logistics_site_id AS siteId, hs.site_code AS siteCode, hs.site_name AS siteName, "
            + "v.status AS status, v.current_site_id AS currentSiteId, "
            + "cs.site_code AS currentSiteCode, cs.site_name AS currentSiteName ";

    String JOINS = "FROM vehicle v "
            + "JOIN logistics_site hs ON hs.logistics_site_id = v.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = v.current_site_id ";

    String FILTERS = "<where>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND hs.site_code = #{siteCode}</if>"
            + "<if test=\"status != null\"> AND v.status = #{status}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND v.plate_no LIKE CONCAT('%', #{keyword}, '%')</if>"
            + "</where>";

    @Select("<script>SELECT " + COLUMNS + JOINS + FILTERS
            + " ORDER BY v.plate_no LIMIT #{limit} OFFSET #{offset}</script>")
    List<WorkbenchVehicleAdminRow> list(@Param("siteCode") String siteCode,
                                        @Param("status") Integer status,
                                        @Param("keyword") String keyword,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) " + JOINS + FILTERS + "</script>")
    long count(@Param("siteCode") String siteCode,
               @Param("status") Integer status,
               @Param("keyword") String keyword);

    @Select("SELECT " + COLUMNS + JOINS + "WHERE v.vehicle_id = #{vehicleId}")
    Optional<WorkbenchVehicleAdminRow> findById(@Param("vehicleId") String vehicleId);

    @Select("SELECT " + COLUMNS + JOINS + "WHERE v.plate_no = #{plateNo}")
    Optional<WorkbenchVehicleAdminRow> findByPlate(@Param("plateNo") String plateNo);

    @Insert("INSERT INTO vehicle (vehicle_id, plate_no, vehicle_type, load_weight, "
            + "logistics_site_id, current_site_id, status) VALUES ("
            + "#{vehicleId}, #{plateNo}, #{vehicleType}, #{loadWeight}, "
            + "#{siteId}, #{currentSiteId}, #{status})")
    void insert(@Param("vehicleId") String vehicleId,
                @Param("plateNo") String plateNo,
                @Param("vehicleType") Integer vehicleType,
                @Param("loadWeight") BigDecimal loadWeight,
                @Param("siteId") String siteId,
                @Param("currentSiteId") String currentSiteId,
                @Param("status") Integer status);

    @Update("UPDATE vehicle SET plate_no = #{plateNo}, vehicle_type = #{vehicleType}, "
            + "load_weight = #{loadWeight}, logistics_site_id = #{siteId} "
            + "WHERE vehicle_id = #{vehicleId}")
    int update(@Param("vehicleId") String vehicleId,
               @Param("plateNo") String plateNo,
               @Param("vehicleType") Integer vehicleType,
               @Param("loadWeight") BigDecimal loadWeight,
               @Param("siteId") String siteId);

    @Update("UPDATE vehicle SET current_site_id = #{siteId} WHERE vehicle_id = #{vehicleId}")
    int updateCurrentSite(@Param("vehicleId") String vehicleId,
                          @Param("siteId") String siteId);

    @Update("UPDATE vehicle SET status = #{status} WHERE vehicle_id = #{vehicleId}")
    int updateStatus(@Param("vehicleId") String vehicleId,
                     @Param("status") Integer status);
}
