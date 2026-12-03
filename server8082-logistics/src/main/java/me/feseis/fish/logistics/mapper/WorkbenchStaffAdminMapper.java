package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WorkbenchStaffAdminRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理端员工列表与状态维护。只启停不删行。
 */
public interface WorkbenchStaffAdminMapper {

    String COLUMNS = "st.logistics_staff_id AS staffId, st.staff_no AS staffNo, "
            + "st.staff_name AS staffName, st.staff_phone AS staffPhone, st.staff_role AS staffRole, "
            + "st.logistics_site_id AS siteId, hs.site_code AS siteCode, hs.site_name AS siteName, "
            + "st.enabled AS enabled, st.hired_at AS hiredAt, st.left_at AS leftAt ";

    String FILTERS = "<where>"
            + "<if test=\"siteCode != null and siteCode != ''\"> AND hs.site_code = #{siteCode}</if>"
            + "<if test=\"role != null\"> AND st.staff_role = #{role}</if>"
            + "<if test=\"enabled != null\"> AND st.enabled = #{enabled}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (st.staff_no LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR st.staff_name LIKE CONCAT('%', #{keyword}, '%') "
            + "  OR st.staff_phone LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "</where>";

    @Select("<script>SELECT " + COLUMNS
            + "FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + FILTERS
            + " ORDER BY st.staff_no LIMIT #{limit} OFFSET #{offset}</script>")
    List<WorkbenchStaffAdminRow> list(@Param("siteCode") String siteCode,
                                      @Param("role") Integer role,
                                      @Param("enabled") Integer enabled,
                                      @Param("keyword") String keyword,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + FILTERS
            + "</script>")
    long count(@Param("siteCode") String siteCode,
               @Param("role") Integer role,
               @Param("enabled") Integer enabled,
               @Param("keyword") String keyword);

    @Select("SELECT " + COLUMNS
            + "FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + "WHERE st.logistics_staff_id = #{staffId}")
    Optional<WorkbenchStaffAdminRow> findById(@Param("staffId") String staffId);

    @Update("UPDATE logistics_staff SET staff_role = #{staffRole}, logistics_site_id = #{siteId} "
            + "WHERE logistics_staff_id = #{staffId}")
    int updateRoleAndSite(@Param("staffId") String staffId,
                          @Param("staffRole") Integer staffRole,
                          @Param("siteId") String siteId);

    @Update("UPDATE logistics_staff SET enabled = 0, left_at = NOW() "
            + "WHERE logistics_staff_id = #{staffId}")
    int deactivate(@Param("staffId") String staffId);

    @Update("UPDATE logistics_staff SET enabled = 1, left_at = NULL, hired_at = NOW() "
            + "WHERE logistics_staff_id = #{staffId}")
    int reactivate(@Param("staffId") String staffId);
}
