package me.feseis.fish.logistics.service.workbench.admin;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.model.HandoverRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 管理端交接单作废：仅待发且未装车的交接单可作废。
 */
@Service
@RequiredArgsConstructor
public class HandoverAdminService {

    private final HandoverMapper handoverMapper;
    private final TransactionTemplate transactionTemplate;

    public void voidHandover(String handoverId) {
        transactionTemplate.executeWithoutResult(tx -> {
            HandoverRow locked = handoverMapper.findByIdForUpdate(handoverId)
                    .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "交接单不存在"));
            if (locked.getStatus() == null || locked.getStatus() != 0
                    || handoverMapper.countLoadedItems(handoverId) > 0) {
                throw BizException.of(ErrorCode.DATA_CONFLICT, "仅待发且未装车的交接单可作废");
            }
            if (handoverMapper.markVoided(handoverId) != 1) {
                throw BizException.of(ErrorCode.DATA_CONFLICT, "交接单状态已变更，请刷新后重试");
            }
        });
    }
}
