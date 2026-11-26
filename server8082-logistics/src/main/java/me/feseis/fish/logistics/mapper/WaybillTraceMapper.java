package me.feseis.fish.logistics.mapper;

import java.util.List;
import me.feseis.fish.logistics.mapper.model.WaybillTraceRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface WaybillTraceMapper {

    @Insert("INSERT INTO waybill_trace (waybill_id, operator_type, operator_id, operator_name, "
            + "trace_action_id, status_after, biz_status_after, logistics_site_id, occurred_at) VALUES ("
            + "#{waybillId}, #{operatorType}, #{operatorId}, #{operatorName}, "
            + "#{traceActionId}, #{statusAfter}, #{bizStatusAfter}, #{logisticsSiteId}, #{occurredAt})")
    void insert(WaybillTraceRow row);

    @Select("SELECT t.waybill_trace_id, t.waybill_id, t.operator_type, t.operator_id, t.operator_name, "
            + "t.trace_action_id, a.action_name, t.status_after, t.biz_status_after, t.logistics_site_id, "
            + "s.site_code, s.site_name, t.occurred_at, t.created_at "
            + "FROM waybill_trace t "
            + "LEFT JOIN trace_action a ON a.trace_action_id = t.trace_action_id "
            + "LEFT JOIN logistics_site s ON s.logistics_site_id = t.logistics_site_id "
            + "WHERE t.waybill_id = #{waybillId} "
            + "ORDER BY t.occurred_at ASC, t.waybill_trace_id ASC")
    List<WaybillTraceRow> listByWaybillId(@Param("waybillId") String waybillId);
}
