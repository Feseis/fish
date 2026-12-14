package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.DeliveryCourierRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskActiveItemRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskItemDetailRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskListRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 派送任务与清单读写。任务号取号在业务事务内完成。
 */
public interface DeliveryTaskMapper {

    String TASK_COLUMNS = "t.delivery_task_id, t.delivery_task_no, t.site_id, s.site_code AS site_code, "
            + "t.courier_staff_id, t.courier_name, t.courier_phone, t.area_summary, t.status, "
            + "t.started_at, t.completed_at, t.created_by_name, t.created_at, "
            + "(SELECT COUNT(*) FROM delivery_task_item i "
            + " WHERE i.delivery_task_id = t.delivery_task_id) AS total_items, "
            + "(SELECT COUNT(*) FROM delivery_task_item i "
            + " WHERE i.delivery_task_id = t.delivery_task_id AND i.result = 1) AS signed_items, "
            + "(SELECT COUNT(*) FROM delivery_task_item i "
            + " WHERE i.delivery_task_id = t.delivery_task_id AND i.result = 2) AS failed_items ";

    /** 本站待规划候选：正向已入站/重派且收件地由本站覆盖，退回退回中且寄件地由本站覆盖；均无占用任务、无待生效取消。 */
    @Select("SELECT w.* FROM waybill w "
            + "WHERE w.exception_status = 0 "
            + "AND ((w.biz_status = 0 AND w.status IN (10, 4) "
            + "  AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.receiver_adcode AND a.logistics_site_id = #{siteId})) "
            + " OR (w.biz_status = 2 AND w.status = 10 "
            + "  AND EXISTS (SELECT 1 FROM logistics_site_area a "
            + "   WHERE a.adcode = w.sender_adcode AND a.logistics_site_id = #{siteId}))) "
            + "AND w.current_site_id = #{siteId} "
            + "AND NOT EXISTS (SELECT 1 FROM delivery_task_item i "
            + " WHERE i.waybill_id = w.waybill_id AND i.active = 1) "
            + "AND NOT EXISTS (SELECT 1 FROM waybill_cancel c "
            + " WHERE c.waybill_id = w.waybill_id AND c.status = 1) "
            + "ORDER BY CASE WHEN w.biz_status IN (2, 3) THEN w.sender_district "
            + " ELSE w.receiver_district END ASC, "
            + "CASE WHEN w.biz_status IN (2, 3) THEN w.sender_detail_addr "
            + " ELSE w.receiver_detail_addr END ASC, w.waybill_id ASC")
    List<WaybillRow> listCandidates(@Param("siteId") String siteId);

    /** 本站在职快递员，按工号排序。 */
    @Select("SELECT logistics_staff_id AS staff_id, staff_no, staff_name, staff_phone "
            + "FROM logistics_staff "
            + "WHERE logistics_site_id = #{siteId} AND staff_role = 1 AND enabled = 1 "
            + "ORDER BY staff_no")
    List<DeliveryCourierRow> listCouriers(@Param("siteId") String siteId);

    @Insert("INSERT INTO delivery_task (delivery_task_id, delivery_task_no, site_id, "
            + "courier_staff_id, courier_name, courier_phone, area_summary, status, "
            + "created_by_name) VALUES ("
            + "#{deliveryTaskId}, #{deliveryTaskNo}, #{siteId}, "
            + "#{courierStaffId}, #{courierName}, #{courierPhone}, #{areaSummary}, #{status}, "
            + "#{createdByName})")
    void insertTask(DeliveryTaskRow row);

    @Insert("INSERT INTO delivery_task_item (delivery_task_id, waybill_id, sort_no, active) "
            + "VALUES (#{deliveryTaskId}, #{waybillId}, #{sortNo}, 1)")
    void insertItem(@Param("deliveryTaskId") String deliveryTaskId,
                    @Param("waybillId") String waybillId,
                    @Param("sortNo") int sortNo);

    @Select("SELECT * FROM delivery_task WHERE delivery_task_id = #{deliveryTaskId}")
    Optional<DeliveryTaskRow> findById(@Param("deliveryTaskId") String deliveryTaskId);

    @Select("SELECT * FROM delivery_task WHERE delivery_task_id = #{deliveryTaskId} FOR UPDATE")
    Optional<DeliveryTaskRow> findByIdForUpdate(@Param("deliveryTaskId") String deliveryTaskId);

    /** 开始派送前逐票锁定运单，按清单序号。 */
    @Select("SELECT w.* FROM delivery_task_item i JOIN waybill w ON w.waybill_id = i.waybill_id "
            + "WHERE i.delivery_task_id = #{deliveryTaskId} AND i.active = 1 "
            + "ORDER BY i.sort_no FOR UPDATE")
    List<WaybillRow> listTaskWaybillsForUpdate(@Param("deliveryTaskId") String deliveryTaskId);

    @Update("UPDATE delivery_task SET status = 1, started_at = #{startedAt} "
            + "WHERE delivery_task_id = #{deliveryTaskId} AND status = 0")
    int markStarted(@Param("deliveryTaskId") String deliveryTaskId,
                    @Param("startedAt") LocalDateTime startedAt);

    @Update("UPDATE delivery_task SET status = 2, completed_at = #{completedAt} "
            + "WHERE delivery_task_id = #{deliveryTaskId} AND status = 1")
    int markCompleted(@Param("deliveryTaskId") String deliveryTaskId,
                      @Param("completedAt") LocalDateTime completedAt);

    @Update("UPDATE delivery_task SET status = 3 "
            + "WHERE delivery_task_id = #{deliveryTaskId} AND status = 0")
    int markVoided(@Param("deliveryTaskId") String deliveryTaskId);

    @Update("UPDATE delivery_task_item SET active = NULL "
            + "WHERE delivery_task_id = #{deliveryTaskId} AND active = 1")
    int releaseItems(@Param("deliveryTaskId") String deliveryTaskId);

    @Update("UPDATE delivery_task_item SET result = #{result}, finished_at = #{finishedAt} "
            + "WHERE id = #{id} AND result IS NULL")
    int updateItemResult(@Param("id") Long id,
                         @Param("result") int result,
                         @Param("finishedAt") LocalDateTime finishedAt);

    /** 未处理：结果为空且运单未挂异常。异常票视为已处理，便于结束任务。 */
    @Select("SELECT COUNT(*) FROM delivery_task_item i JOIN waybill w ON w.waybill_id = i.waybill_id "
            + "WHERE i.delivery_task_id = #{deliveryTaskId} "
            + "AND i.result IS NULL AND w.exception_status <> 1")
    int countUnprocessed(@Param("deliveryTaskId") String deliveryTaskId);

    /** 任务完成前把仍未处理的异常票标记为跳过，保证清单与任务状态一致。 */
    @Update("UPDATE delivery_task_item i JOIN waybill w ON w.waybill_id = i.waybill_id "
            + "SET i.result = 3, i.finished_at = #{finishedAt} "
            + "WHERE i.delivery_task_id = #{deliveryTaskId} "
            + "AND i.result IS NULL AND w.exception_status = 1")
    int markExceptionItemsSkipped(@Param("deliveryTaskId") String deliveryTaskId,
                                  @Param("finishedAt") LocalDateTime finishedAt);

    @Select("<script>SELECT " + TASK_COLUMNS
            + "FROM delivery_task t JOIN logistics_site s ON s.logistics_site_id = t.site_id "
            + "WHERE t.site_id = #{siteId} "
            + "<if test='status != null'> AND t.status = #{status} </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (t.delivery_task_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR t.courier_name LIKE CONCAT('%', #{keyword}, '%') "
            + " OR t.area_summary LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + " ORDER BY t.created_at DESC, t.delivery_task_id DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<DeliveryTaskListRow> listTasks(@Param("siteId") String siteId,
                                        @Param("status") Integer status,
                                        @Param("keyword") String keyword,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM delivery_task t WHERE t.site_id = #{siteId} "
            + "<if test='status != null'> AND t.status = #{status} </if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (t.delivery_task_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR t.courier_name LIKE CONCAT('%', #{keyword}, '%') "
            + " OR t.area_summary LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if></script>")
    long countTasks(@Param("siteId") String siteId,
                    @Param("status") Integer status,
                    @Param("keyword") String keyword);

    String TASK_DETAIL_COLUMNS = "SELECT " + TASK_COLUMNS
            + "FROM delivery_task t JOIN logistics_site s ON s.logistics_site_id = t.site_id ";

    @Select(TASK_DETAIL_COLUMNS + "WHERE t.delivery_task_id = #{deliveryTaskId}")
    Optional<DeliveryTaskListRow> findDetail(@Param("deliveryTaskId") String deliveryTaskId);

    @Select(TASK_DETAIL_COLUMNS
            + "WHERE t.delivery_task_id = #{deliveryTaskId} AND t.courier_staff_id = #{staffId}")
    Optional<DeliveryTaskListRow> findDetailByCourier(@Param("deliveryTaskId") String deliveryTaskId,
                                                      @Param("staffId") String staffId);

    @Select("SELECT " + TASK_COLUMNS
            + "FROM delivery_task t JOIN logistics_site s ON s.logistics_site_id = t.site_id "
            + "WHERE t.courier_staff_id = #{staffId} AND t.status IN (0, 1) "
            + "ORDER BY t.created_at DESC, t.delivery_task_id DESC")
    List<DeliveryTaskListRow> listByCourier(@Param("staffId") String staffId);

    @Select("SELECT i.id, i.waybill_id, w.waybill_no, i.sort_no, "
            + "CASE WHEN w.biz_status IN (2, 3) THEN w.sender_name "
            + " ELSE w.receiver_name END AS receiver_name, "
            + "CASE WHEN w.biz_status IN (2, 3) THEN w.sender_phone "
            + " ELSE w.receiver_phone END AS receiver_phone, "
            + "CASE WHEN w.biz_status IN (2, 3) "
            + " THEN CONCAT(w.sender_province, w.sender_city, w.sender_district, "
            + "  w.sender_detail_addr) "
            + " ELSE CONCAT(w.receiver_province, w.receiver_city, w.receiver_district, "
            + "  w.receiver_detail_addr) END AS receiver_address, "
            + "w.item_name, w.item_weight, w.pay_method, w.biz_status, "
            + "CASE WHEN COALESCE(w.biz_status, 0) = 0 AND w.pay_method = 1 "
            + " AND w.receiver_code IS NOT NULL AND w.receiver_code <> '' "
            + " THEN 1 ELSE 0 END AS requires_receiver_code, "
            + "i.result, i.finished_at "
            + "FROM delivery_task_item i JOIN waybill w ON w.waybill_id = i.waybill_id "
            + "WHERE i.delivery_task_id = #{deliveryTaskId} "
            + "ORDER BY i.sort_no ASC, i.id ASC")
    List<DeliveryTaskItemDetailRow> listItems(@Param("deliveryTaskId") String deliveryTaskId);

    /** 运单当前占用的清单行，连同任务状态与快递员。 */
    @Select("SELECT i.id, i.delivery_task_id, i.waybill_id, i.active, "
            + "t.status AS task_status, t.courier_staff_id "
            + "FROM delivery_task_item i JOIN delivery_task t "
            + " ON t.delivery_task_id = i.delivery_task_id "
            + "WHERE i.waybill_id = #{waybillId} AND i.active = 1 "
            + "ORDER BY i.id DESC LIMIT 1")
    Optional<DeliveryTaskActiveItemRow> findActiveItem(@Param("waybillId") String waybillId);

    /** 运单是否被待派送任务占用，取消/异常/丢件前校验。 */
    @Select("SELECT COUNT(*) FROM delivery_task_item i JOIN delivery_task t "
            + " ON t.delivery_task_id = i.delivery_task_id "
            + "WHERE i.waybill_id = #{waybillId} AND i.active = 1 AND t.status = 0")
    int countPendingOccupied(@Param("waybillId") String waybillId);

    @Select("SELECT COUNT(*) FROM delivery_task WHERE courier_staff_id = #{staffId} "
            + "AND status IN (0, 1)")
    int countActiveByCourier(@Param("staffId") String staffId);
}
