package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillExceptionMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.mapper.model.WaybillExceptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.vo.waybill.WaybillExceptionReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillOperationRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 异常标记与解除。异常是独立维度 exception_status，不覆盖运输阶段。
 * 标记范围（D-106 收紧）：biz=0、exception=0、status=1/2/10、无进行中交接单、无待生效取消。
 * 只允许在职物流员工操作，不走审核。
 */
@Service
@RequiredArgsConstructor
public class WaybillExceptionService {

    private static final int OP_STAFF = 2;
    private static final int TRACE_EXCEPTION = 7;
    private static final int TRACE_EXCEPTION_RESOLVED = 13;

    private final WaybillMapper waybillMapper;
    private final WaybillExceptionMapper waybillExceptionMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final HandoverMapper handoverMapper;
    private final WaybillTraceService traceService;
    private final WaybillStateMachine stateMachine;
    private final StaffGuard staffGuard;
    private final DeliveryTaskGuard deliveryTaskGuard;
    private final TransactionTemplate transactionTemplate;

    public WaybillOperationRespVO mark(String accountId, String waybillId, WaybillExceptionReqVO req) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        return transactionTemplate.execute(tx -> {
            WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
            deliveryTaskGuard.rejectIfPendingOccupied(waybillId);
            if (handoverMapper.countActiveItem(waybillId) > 0) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单已进入交接单，不能标记异常");
            }
            if (waybillCancelMapper.countPending(waybillId) > 0) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单存在待生效取消，不能标记异常");
            }

            WaybillState to = stateMachine.fire(locked, WaybillEvent.EXCEPTION_MARK);

            WaybillExceptionRow row = new WaybillExceptionRow();
            row.setWaybillExceptionId(UUID.randomUUID().toString());
            row.setWaybillId(waybillId);
            row.setExceptionReasonId(req.exceptionReasonId());
            row.setExceptionRemark(req.exceptionRemark());
            row.setOperatorType(OP_STAFF);
            row.setOperatorId(staff.getLogisticsStaffId());
            row.setOperatorName(staff.getStaffName());
            row.setStatusBefore(to.status());
            waybillExceptionMapper.insert(row);

            traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                    TRACE_EXCEPTION, to, null, LocalDateTime.now());

            return new WaybillOperationRespVO(waybillId, locked.getWaybillNo(), to.status());
        });
    }

    public WaybillOperationRespVO resolve(String accountId, String waybillId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        return transactionTemplate.execute(tx -> {
            WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
            WaybillExceptionRow latest = waybillExceptionMapper.findLatestByWaybillId(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                            "异常记录缺失，无法解除"));

            WaybillState to = stateMachine.fire(locked, WaybillEvent.EXCEPTION_RESOLVE);
            waybillExceptionMapper.markResolved(latest.getWaybillExceptionId(), LocalDateTime.now());
            traceService.write(waybillId, OP_STAFF, staff.getLogisticsStaffId(), staff.getStaffName(),
                    TRACE_EXCEPTION_RESOLVED, to, null, LocalDateTime.now());

            return new WaybillOperationRespVO(waybillId, locked.getWaybillNo(), to.status());
        });
    }
}
