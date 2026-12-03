package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WorkbenchLineAdminRow;
import me.feseis.fish.logistics.mapper.model.WorkbenchRouteAdminRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理端运输线路与路由规则列表、增改。停用不删行。
 */
public interface WorkbenchLineAdminMapper {

    String LINE_COLUMNS = "l.transport_line_id AS lineId, l.line_code AS lineCode, "
            + "l.origin_site_id AS originSiteId, os.site_code AS originSiteCode, "
            + "os.site_name AS originSiteName, l.dest_site_id AS destSiteId, "
            + "ds.site_code AS destSiteCode, ds.site_name AS destSiteName, "
            + "l.line_type AS lineType, l.transit_hours AS transitHours, l.enabled AS enabled ";

    String LINE_JOINS = "FROM transport_line l "
            + "JOIN logistics_site os ON os.logistics_site_id = l.origin_site_id "
            + "JOIN logistics_site ds ON ds.logistics_site_id = l.dest_site_id ";

    String LINE_FILTERS = "<where>"
            + "<if test=\"lineType != null\"> AND l.line_type = #{lineType}</if>"
            + "<if test=\"enabled != null\"> AND l.enabled = #{enabled}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (l.line_code LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR os.site_name LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR ds.site_name LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "</where>";

    String ROUTE_COLUMNS = "r.route_rule_id AS routeId, r.current_site_id AS currentSiteId, "
            + "s.site_code AS siteCode, s.site_name AS siteName, "
            + "r.dest_adcode_prefix AS destAdcodePrefix, r.transport_line_id AS lineId, "
            + "l.line_code AS lineCode, r.enabled AS enabled ";

    String ROUTE_JOINS = "FROM route_rule r "
            + "JOIN logistics_site s ON s.logistics_site_id = r.current_site_id "
            + "JOIN transport_line l ON l.transport_line_id = r.transport_line_id ";

    String ROUTE_FILTERS = "<where>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND s.site_code = #{siteCode}</if>"
            + "<if test=\"enabled != null\"> AND r.enabled = #{enabled}</if>"
            + "</where>";

    @Select("<script>SELECT " + LINE_COLUMNS + LINE_JOINS + LINE_FILTERS
            + " ORDER BY l.line_code LIMIT #{limit} OFFSET #{offset}</script>")
    List<WorkbenchLineAdminRow> listLines(@Param("lineType") Integer lineType,
                                          @Param("enabled") Integer enabled,
                                          @Param("keyword") String keyword,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) " + LINE_JOINS + LINE_FILTERS + "</script>")
    long countLines(@Param("lineType") Integer lineType,
                    @Param("enabled") Integer enabled,
                    @Param("keyword") String keyword);

    @Select("SELECT " + LINE_COLUMNS + LINE_JOINS + "WHERE l.transport_line_id = #{lineId}")
    Optional<WorkbenchLineAdminRow> findLineById(@Param("lineId") String lineId);

    @Select("SELECT " + LINE_COLUMNS + LINE_JOINS + "WHERE l.line_code = #{lineCode}")
    Optional<WorkbenchLineAdminRow> findLineByCode(@Param("lineCode") String lineCode);

    @Select("<script>SELECT COUNT(*) FROM transport_line "
            + "WHERE origin_site_id = #{originSiteId} AND dest_site_id = #{destSiteId} "
            + "AND line_type = #{lineType}"
            + "<if test=\"excludeId != null and excludeId != ''\">"
            + " AND transport_line_id &lt;&gt; #{excludeId}</if></script>")
    long countSameLine(@Param("originSiteId") String originSiteId,
                       @Param("destSiteId") String destSiteId,
                       @Param("lineType") Integer lineType,
                       @Param("excludeId") String excludeId);

    @Insert("INSERT INTO transport_line (transport_line_id, line_code, origin_site_id, "
            + "dest_site_id, line_type, transit_hours, enabled) VALUES ("
            + "#{lineId}, #{lineCode}, #{originSiteId}, #{destSiteId}, "
            + "#{lineType}, #{transitHours}, 1)")
    void insertLine(@Param("lineId") String lineId,
                    @Param("lineCode") String lineCode,
                    @Param("originSiteId") String originSiteId,
                    @Param("destSiteId") String destSiteId,
                    @Param("lineType") Integer lineType,
                    @Param("transitHours") Integer transitHours);

    @Update("UPDATE transport_line SET line_code = #{lineCode}, origin_site_id = #{originSiteId}, "
            + "dest_site_id = #{destSiteId}, line_type = #{lineType}, transit_hours = #{transitHours} "
            + "WHERE transport_line_id = #{lineId}")
    int updateLine(@Param("lineId") String lineId,
                   @Param("lineCode") String lineCode,
                   @Param("originSiteId") String originSiteId,
                   @Param("destSiteId") String destSiteId,
                   @Param("lineType") Integer lineType,
                   @Param("transitHours") Integer transitHours);

    @Update("UPDATE transport_line SET enabled = #{enabled} WHERE transport_line_id = #{lineId}")
    int setLineEnabled(@Param("lineId") String lineId, @Param("enabled") Integer enabled);

    @Select("<script>SELECT " + ROUTE_COLUMNS + ROUTE_JOINS + ROUTE_FILTERS
            + " ORDER BY s.site_code, r.dest_adcode_prefix LIMIT #{limit} OFFSET #{offset}</script>")
    List<WorkbenchRouteAdminRow> listRoutes(@Param("siteCode") String siteCode,
                                            @Param("enabled") Integer enabled,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) " + ROUTE_JOINS + ROUTE_FILTERS + "</script>")
    long countRoutes(@Param("siteCode") String siteCode,
                     @Param("enabled") Integer enabled);

    @Select("SELECT " + ROUTE_COLUMNS + ROUTE_JOINS + "WHERE r.route_rule_id = #{routeId}")
    Optional<WorkbenchRouteAdminRow> findRouteById(@Param("routeId") String routeId);

    @Select("<script>SELECT COUNT(*) FROM route_rule "
            + "WHERE current_site_id = #{currentSiteId} AND dest_adcode_prefix = #{destAdcodePrefix}"
            + "<if test=\"excludeId != null and excludeId != ''\">"
            + " AND route_rule_id &lt;&gt; #{excludeId}</if></script>")
    long countSameRoute(@Param("currentSiteId") String currentSiteId,
                        @Param("destAdcodePrefix") String destAdcodePrefix,
                        @Param("excludeId") String excludeId);

    @Insert("INSERT INTO route_rule (route_rule_id, current_site_id, dest_adcode_prefix, "
            + "transport_line_id, enabled) VALUES ("
            + "#{routeId}, #{currentSiteId}, #{destAdcodePrefix}, #{transportLineId}, 1)")
    void insertRoute(@Param("routeId") String routeId,
                     @Param("currentSiteId") String currentSiteId,
                     @Param("destAdcodePrefix") String destAdcodePrefix,
                     @Param("transportLineId") String transportLineId);

    @Update("UPDATE route_rule SET current_site_id = #{currentSiteId}, "
            + "dest_adcode_prefix = #{destAdcodePrefix}, transport_line_id = #{transportLineId} "
            + "WHERE route_rule_id = #{routeId}")
    int updateRoute(@Param("routeId") String routeId,
                    @Param("currentSiteId") String currentSiteId,
                    @Param("destAdcodePrefix") String destAdcodePrefix,
                    @Param("transportLineId") String transportLineId);

    @Update("UPDATE route_rule SET enabled = #{enabled} WHERE route_rule_id = #{routeId}")
    int setRouteEnabled(@Param("routeId") String routeId, @Param("enabled") Integer enabled);
}
