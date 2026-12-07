package me.feseis.fish.logistics.mapper;

import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.DriverLocationRow;
import me.feseis.fish.logistics.mapper.model.StaffOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface StaffMapper {

    /** 一个账号最多一条人员记录（uk_auth_account），只取在职的。 */
    @Select("SELECT logistics_staff_id, auth_account_id, staff_no, staff_name, staff_phone, staff_role, "
            + "logistics_site_id, enabled, hired_at, left_at "
            + "FROM logistics_staff WHERE auth_account_id = #{accountId} AND enabled = 1")
    Optional<StaffRow> findOnDutyByAccountId(@Param("accountId") String accountId);

    /** 任意状态，用于入职前判断账号是否已有员工记录。 */
    @Select("SELECT logistics_staff_id, auth_account_id, staff_no, staff_name, staff_phone, staff_role, "
            + "logistics_site_id, enabled, hired_at, left_at "
            + "FROM logistics_staff WHERE auth_account_id = #{accountId}")
    Optional<StaffRow> findByAccountId(@Param("accountId") String accountId);

    /** 姓名变更同步：按账号更新速运员工姓名，无记录返回 0。 */
    @Update("UPDATE logistics_staff SET staff_name = #{staffName} WHERE auth_account_id = #{accountId}")
    int updateNameByAccountId(@Param("accountId") String accountId,
                              @Param("staffName") String staffName);

    @Insert("INSERT INTO logistics_staff (logistics_staff_id, auth_account_id, staff_no, staff_name, "
            + "staff_phone, staff_role, logistics_site_id, current_site_id, enabled, hired_at) VALUES ("
            + "#{logisticsStaffId}, #{authAccountId}, #{staffNo}, #{staffName}, "
            + "#{staffPhone}, #{staffRole}, #{logisticsSiteId}, #{logisticsSiteId}, #{enabled}, #{hiredAt})")
    void insert(StaffRow row);

    @Select("SELECT st.logistics_staff_id AS staff_id, st.staff_name, st.staff_phone, st.staff_role, "
            + "st.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "st.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name "
            + "FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id "
            + "WHERE st.enabled = 1 AND st.staff_role = #{staffRole} "
            + "AND NOT EXISTS (SELECT 1 FROM handover h WHERE h.driver_staff_id = st.logistics_staff_id "
            + " AND h.status IN (0, 1)) "
            + "ORDER BY cs.site_code, st.staff_name")
    List<StaffOptionRow> listOnDutyByRole(@Param("staffRole") int staffRole);

    @Select("SELECT st.logistics_staff_id AS staff_id, st.staff_name, st.staff_phone, st.staff_role, "
            + "st.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "st.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name "
            + "FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id "
            + "WHERE st.logistics_staff_id = #{staffId} AND st.enabled = 1")
    Optional<StaffOptionRow> findOnDutyById(@Param("staffId") String staffId);

    /** 占用校验前锁定司机行，串行化同一司机的并发建单。 */
    @Select("SELECT logistics_staff_id AS staff_id, staff_name, staff_phone, staff_role, "
            + "logistics_site_id AS site_id, current_site_id "
            + "FROM logistics_staff WHERE logistics_staff_id = #{staffId} AND enabled = 1 FOR UPDATE")
    Optional<StaffOptionRow> findOnDutyByIdForUpdate(@Param("staffId") String staffId);

    @Update("UPDATE logistics_staff SET current_site_id = #{siteId} "
            + "WHERE logistics_staff_id = #{staffId}")
    int updateCurrentSite(@Param("staffId") String staffId,
                          @Param("siteId") String siteId);

    /** 工作台复位预览：全部司机，带归属/当前位置与占用标记。 */
    @Select("SELECT st.logistics_staff_id AS staff_id, st.staff_no, st.staff_name, st.staff_phone, "
            + "st.logistics_site_id AS site_id, hs.site_code, hs.site_name, "
            + "st.current_site_id, cs.site_code AS current_site_code, cs.site_name AS current_site_name, "
            + "EXISTS (SELECT 1 FROM handover h WHERE h.driver_staff_id = st.logistics_staff_id "
            + " AND h.status IN (0, 1)) AS occupied "
            + "FROM logistics_staff st "
            + "JOIN logistics_site hs ON hs.logistics_site_id = st.logistics_site_id "
            + "LEFT JOIN logistics_site cs ON cs.logistics_site_id = st.current_site_id "
            + "WHERE st.staff_role = 3 "
            + "ORDER BY st.staff_no")
    List<DriverLocationRow> listDriversWithLocation();

    /** 把未被未完成交接单占用的司机复位回归属网点。 */
    @Update("UPDATE logistics_staff st SET st.current_site_id = st.logistics_site_id "
            + "WHERE st.staff_role = 3 "
            + "AND (st.current_site_id IS NULL OR st.current_site_id <> st.logistics_site_id) "
            + "AND NOT EXISTS (SELECT 1 FROM handover h "
            + " WHERE h.driver_staff_id = st.logistics_staff_id AND h.status IN (0, 1))")
    int resetIdleDriverCurrentSite();

    /** 到达后定向复位本单司机回归属网点；仍被其他未完成交接单占用时跳过。 */
    @Update("UPDATE logistics_staff st SET st.current_site_id = st.logistics_site_id "
            + "WHERE st.logistics_staff_id = #{staffId} AND st.staff_role = 3 "
            + "AND (st.current_site_id IS NULL OR st.current_site_id <> st.logistics_site_id) "
            + "AND NOT EXISTS (SELECT 1 FROM handover h "
            + " WHERE h.driver_staff_id = st.logistics_staff_id AND h.status IN (0, 1))")
    int resetCurrentSiteIfIdle(@Param("staffId") String staffId);
}
