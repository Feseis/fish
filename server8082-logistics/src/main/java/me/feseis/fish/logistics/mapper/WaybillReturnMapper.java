package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface WaybillReturnMapper {

    @Insert("INSERT INTO waybill_return (waybill_return_id, waybill_id, return_reason_id, return_remark, "
            + "operator_type, operator_id, operator_name, status_before, completed_at) VALUES ("
            + "#{waybillReturnId}, #{waybillId}, #{returnReasonId}, #{returnRemark}, "
            + "#{operatorType}, #{operatorId}, #{operatorName}, #{statusBefore}, NULL)")
    void insert(@Param("waybillReturnId") String waybillReturnId,
                @Param("waybillId") String waybillId,
                @Param("returnReasonId") Integer returnReasonId,
                @Param("returnRemark") String returnRemark,
                @Param("operatorType") Integer operatorType,
                @Param("operatorId") String operatorId,
                @Param("operatorName") String operatorName,
                @Param("statusBefore") Integer statusBefore);

    /** 退回签收时间；只回写最近一条未完成的退回记录。 */
    @Update("UPDATE waybill_return SET completed_at = #{now} "
            + "WHERE waybill_id = #{waybillId} AND completed_at IS NULL")
    int markCompleted(@Param("waybillId") String waybillId,
                      @Param("now") LocalDateTime now);

    /** 最近一条退回记录，用于建退回运费欠费单。 */
    @Select("SELECT waybill_return_id FROM waybill_return WHERE waybill_id = #{waybillId} "
            + "ORDER BY created_at DESC, waybill_return_id DESC LIMIT 1")
    java.util.Optional<String> findLatestIdByWaybill(@Param("waybillId") String waybillId);
}
