package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.WaybillTraceMapper;
import me.feseis.fish.logistics.mapper.model.WaybillTraceRow;
import me.feseis.fish.logistics.state.WaybillState;
import org.springframework.stereotype.Service;

/**
 * 轨迹写入与查询。append-only，不更新、不删除。
 */
@Service
@RequiredArgsConstructor
public class WaybillTraceService {

    private final WaybillTraceMapper waybillTraceMapper;

    public void write(String waybillId,
                      int operatorType,
                      String operatorId,
                      String operatorName,
                      int traceActionId,
                      int statusAfter) {
        write(waybillId, operatorType, operatorId, operatorName,
                traceActionId, statusAfter, null, LocalDateTime.now());
    }

    public void write(String waybillId,
                      int operatorType,
                      String operatorId,
                      String operatorName,
                      int traceActionId,
                      int statusAfter,
                      String logisticsSiteId,
                      LocalDateTime occurredAt) {
        WaybillTraceRow row = new WaybillTraceRow();
        row.setWaybillId(waybillId);
        row.setOperatorType(operatorType);
        row.setOperatorId(operatorId);
        row.setOperatorName(operatorName);
        row.setTraceActionId(traceActionId);
        row.setStatusAfter(statusAfter);
        row.setLogisticsSiteId(logisticsSiteId);
        row.setOccurredAt(occurredAt == null ? LocalDateTime.now() : occurredAt);
        waybillTraceMapper.insert(row);
    }

    /** 同时记录业务分支的轨迹；取消、入站、退回等四维状态变化使用。 */
    public void write(String waybillId,
                      int operatorType,
                      String operatorId,
                      String operatorName,
                      int traceActionId,
                      WaybillState after,
                      String logisticsSiteId,
                      LocalDateTime occurredAt) {
        WaybillTraceRow row = new WaybillTraceRow();
        row.setWaybillId(waybillId);
        row.setOperatorType(operatorType);
        row.setOperatorId(operatorId);
        row.setOperatorName(operatorName);
        row.setTraceActionId(traceActionId);
        row.setStatusAfter(after.status());
        row.setBizStatusAfter(after.bizStatus());
        row.setLogisticsSiteId(logisticsSiteId);
        row.setOccurredAt(occurredAt == null ? LocalDateTime.now() : occurredAt);
        waybillTraceMapper.insert(row);
    }

    public List<WaybillTraceRow> list(String waybillId) {
        return waybillTraceMapper.listByWaybillId(waybillId);
    }
}
