package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WaybillCancelRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface WaybillCancelMapper {

    @Select("SELECT COUNT(*) FROM waybill_cancel WHERE waybill_id = #{waybillId}")
    int countByWaybillId(@Param("waybillId") String waybillId);

    @Select("SELECT COUNT(*) FROM waybill_cancel WHERE waybill_id = #{waybillId} AND status = 1")
    int countPending(@Param("waybillId") String waybillId);

    @Select("SELECT * FROM waybill_cancel WHERE waybill_id = #{waybillId} AND status = 1 "
            + "ORDER BY created_at DESC, waybill_cancel_id DESC LIMIT 1 FOR UPDATE")
    Optional<WaybillCancelRow> findPendingForUpdate(@Param("waybillId") String waybillId);

    @Select("SELECT * FROM waybill_cancel WHERE status = 1 AND created_at < #{deadline} "
            + "ORDER BY created_at, waybill_cancel_id LIMIT #{limit}")
    List<WaybillCancelRow> findExpiredPending(@Param("deadline") LocalDateTime deadline,
                                              @Param("limit") int limit);

    @Select("SELECT * FROM waybill_cancel WHERE waybill_cancel_id = #{waybillCancelId} "
            + "AND status = 1 FOR UPDATE")
    Optional<WaybillCancelRow> findPendingByIdForUpdate(
            @Param("waybillCancelId") String waybillCancelId);

    @Select("<script>SELECT waybill_id FROM waybill_cancel WHERE status = 1 AND waybill_id IN "
            + "<foreach collection='waybillIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>"
            + "</script>")
    List<String> findPendingWaybillIds(@Param("waybillIds") List<String> waybillIds);

    @Insert("INSERT INTO waybill_cancel (waybill_cancel_id, waybill_id, apply_round, cancel_reason_id, "
            + "cancel_remark, operator_type, operator_id, operator_name, status_before, status, "
            + "cancelled_at, invalid_reason) VALUES ("
            + "#{waybillCancelId}, #{waybillId}, #{applyRound}, #{cancelReasonId}, "
            + "#{cancelRemark}, #{operatorType}, #{operatorId}, #{operatorName}, #{statusBefore}, "
            + "#{status}, #{cancelledAt}, #{invalidReason})")
    void insert(WaybillCancelRow row);

    @Update("UPDATE waybill_cancel SET status = 2, cancelled_at = #{now}, invalid_reason = NULL "
            + "WHERE waybill_cancel_id = #{waybillCancelId} AND status = 1")
    int markEffective(@Param("waybillCancelId") String waybillCancelId,
                      @Param("now") LocalDateTime now);

    @Update("UPDATE waybill_cancel SET status = 3, invalid_reason = #{reason} "
            + "WHERE waybill_cancel_id = #{waybillCancelId} AND status = 1")
    int markInvalid(@Param("waybillCancelId") String waybillCancelId,
                    @Param("reason") String reason);
}
