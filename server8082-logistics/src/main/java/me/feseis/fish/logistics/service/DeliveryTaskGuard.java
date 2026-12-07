package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.DeliveryTaskMapper;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskActiveItemRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskRow;
import org.springframework.stereotype.Component;

/**
 * 派送任务守卫：签收/投递失败必须落在当前快递员的派送中任务里；
 * 待派送任务占用运单时禁止取消、异常与丢件。
 */
@Component
@RequiredArgsConstructor
public class DeliveryTaskGuard {

    private static final int TASK_DELIVERING = 1;
    private static final int RESULT_SIGNED = 1;
    private static final int RESULT_FAILED = 2;

    private final DeliveryTaskMapper deliveryTaskMapper;

    /** 运单必须在当前快递员的派送中任务里，否则 409。 */
    public DeliveryTaskActiveItemRow requireDeliveringItem(String waybillId, String staffId) {
        DeliveryTaskActiveItemRow item = deliveryTaskMapper.findActiveItem(waybillId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                        "运单不在派送任务中"));
        if (!Integer.valueOf(TASK_DELIVERING).equals(item.getTaskStatus())
                || !staffId.equals(item.getCourierStaffId())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单不在你的派送中任务里");
        }
        // 统一锁顺序：任务写路径先锁任务行，再锁运单/清单，避免与结束/作废互相死锁。
        DeliveryTaskRow task = deliveryTaskMapper.findByIdForUpdate(item.getDeliveryTaskId())
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        if (!Integer.valueOf(TASK_DELIVERING).equals(task.getStatus())
                || !staffId.equals(task.getCourierStaffId())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单不在你的派送中任务里");
        }
        return item;
    }

    /** 待派送任务占用的运单，取消/异常/丢件前拒绝。 */
    public void rejectIfPendingOccupied(String waybillId) {
        if (deliveryTaskMapper.countPendingOccupied(waybillId) > 0) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "请先作废派送任务");
        }
    }

    public void markSigned(DeliveryTaskActiveItemRow item) {
        if (deliveryTaskMapper.updateItemResult(item.getId(), RESULT_SIGNED,
                LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单已处理，请刷新后重试");
        }
        completeIfAllSigned(item.getDeliveryTaskId());
    }

    public void markFailed(DeliveryTaskActiveItemRow item) {
        if (deliveryTaskMapper.updateItemResult(item.getId(), RESULT_FAILED,
                LocalDateTime.now()) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "运单已处理，请刷新后重试");
        }
    }

    /** 全部签收时任务自动完成并释放清单占用。 */
    public void completeIfAllSigned(String deliveryTaskId) {
        if (deliveryTaskMapper.countNotSigned(deliveryTaskId) != 0) {
            return;
        }
        if (deliveryTaskMapper.markCompleted(deliveryTaskId, LocalDateTime.now()) == 1) {
            deliveryTaskMapper.releaseItems(deliveryTaskId);
        }
    }
}
