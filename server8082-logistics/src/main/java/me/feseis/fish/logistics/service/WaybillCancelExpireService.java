package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.mapper.WaybillCancelMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.WaybillCancelRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 待生效取消的超时收敛：超过 24 小时仍未随入站生效的取消置为已失效，避免运单永久停留在“取消处理中”。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WaybillCancelExpireService {

    private static final int PENDING_HOURS = 24;

    private final WaybillCancelMapper cancelMapper;
    private final WaybillMapper waybillMapper;
    private final TransactionTemplate transactionTemplate;

    /** 扫描并失效一批；每票独立事务，单票失败不影响同批其他票。 */
    public int expire(int limit) {
        LocalDateTime deadline = LocalDateTime.now().minusHours(PENDING_HOURS);
        List<WaybillCancelRow> candidates = cancelMapper.findExpiredPending(deadline, limit);
        int expired = 0;
        for (WaybillCancelRow candidate : candidates) {
            try {
                Boolean done = transactionTemplate.execute(status -> expireOne(candidate));
                if (Boolean.TRUE.equals(done)) {
                    expired++;
                }
            } catch (RuntimeException e) {
                log.warn("待生效取消失效处理失败 waybill={} cancel={}: {}",
                        candidate.getWaybillId(), candidate.getWaybillCancelId(),
                        e.getMessage(), e);
            }
        }
        return expired;
    }

    private boolean expireOne(WaybillCancelRow candidate) {
        WaybillRow waybill = waybillMapper.findByIdForUpdate(candidate.getWaybillId()).orElse(null);
        if (waybill == null) {
            return false;
        }
        WaybillCancelRow pending = cancelMapper
                .findPendingByIdForUpdate(candidate.getWaybillCancelId())
                .orElse(null);
        if (pending == null) {
            return false;
        }
        LocalDateTime deadline = LocalDateTime.now().minusHours(PENDING_HOURS);
        if (pending.getCreatedAt() == null || pending.getCreatedAt().isAfter(deadline)) {
            return false;
        }
        if (cancelMapper.markInvalid(pending.getWaybillCancelId(),
                "待生效取消超过 24 小时未生效") != 1) {
            return false;
        }
        // 取消失效不是取消动作，不写「取消」轨迹，仅留日志供排查
        log.info("待生效取消已失效 waybill={} cancel={}",
                waybill.getWaybillNo(), pending.getWaybillCancelId());
        return true;
    }
}
