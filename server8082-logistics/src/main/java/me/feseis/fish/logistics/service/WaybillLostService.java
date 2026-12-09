package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.LogisticsSmsClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillExceptionMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.WaybillExceptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchWaybillOperationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 管理端登记丢件：写异常原因“丢失”与轨迹，作为理赔前置条件。
 */
@Service
@RequiredArgsConstructor
public class WaybillLostService {

    private static final int OP_SYSTEM = 1;
    private static final int REASON_LOST = 10;
    private static final int TRACE_LOST = 15;
    private static final int STATUS_SIGNED = 5;

    private final WaybillMapper waybillMapper;
    private final WaybillExceptionMapper exceptionMapper;
    private final WaybillCancelMapper waybillCancelMapper;
    private final HandoverMapper handoverMapper;
    private final WaybillTraceService traceService;
    private final WaybillStateMachine stateMachine;
    private final DeliveryTaskGuard deliveryTaskGuard;
    private final LogisticsSmsClient smsClient;
    private final TransactionTemplate transactionTemplate;

    public WorkbenchWaybillOperationVO markLost(String waybillId, String operatorName,
                                                String remark) {
        String name = operatorName == null || operatorName.isBlank() ? "管理员" : operatorName;
        return transactionTemplate.execute(tx -> {
            WaybillRow locked = waybillMapper.findByIdForUpdate(waybillId)
                    .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "运单不存在"));
            int bizStatus = locked.getBizStatus() == null ? 0 : locked.getBizStatus();
            if (bizStatus != 0) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "已取消或退回的运单不能登记丢件");
            }
            if (Integer.valueOf(1).equals(locked.getExceptionStatus())) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单已有未解除异常");
            }
            if (Integer.valueOf(STATUS_SIGNED).equals(locked.getStatus())) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "已签收运单不能登记丢件");
            }
            deliveryTaskGuard.rejectIfPendingOccupied(waybillId);
            // 已封单且尚未装车：包裹仍在网点，不能按运输中丢件登记
            if (handoverMapper.countActiveItem(waybillId) > handoverMapper.countLoadedActiveItem(waybillId)) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单已封单未装车，不能登记丢件");
            }
            if (waybillCancelMapper.countPending(waybillId) > 0) {
                throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单存在待生效取消，不能登记丢件");
            }

            WaybillState to = stateMachine.fire(locked, WaybillEvent.EXCEPTION_MARK);
            WaybillExceptionRow row = new WaybillExceptionRow();
            row.setWaybillExceptionId(UUID.randomUUID().toString());
            row.setWaybillId(waybillId);
            row.setExceptionReasonId(REASON_LOST);
            row.setExceptionRemark(remark);
            row.setOperatorType(OP_SYSTEM);
            row.setOperatorId(null);
            row.setOperatorName(name);
            row.setStatusBefore(to.status());
            exceptionMapper.insert(row);
            traceService.write(waybillId, OP_SYSTEM, null, name, TRACE_LOST, to, null,
                    LocalDateTime.now());

            String senderPhone = locked.getSenderPhone();
            String waybillNo = locked.getWaybillNo();
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        smsClient.sendLostNotice(senderPhone, waybillNo, waybillId);
                    }
                });
            } else {
                smsClient.sendLostNotice(senderPhone, waybillNo, waybillId);
            }

            return new WorkbenchWaybillOperationVO(waybillId, locked.getWaybillNo(),
                    to.status(), to.bizStatus(), to.exceptionStatus());
        });
    }
}
