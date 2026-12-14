package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 收件码错误计数：独立事务提交，避免签收事务回滚把错误次数一并撤销。
 */
@Component
@RequiredArgsConstructor
public class ReceiverCodeGuard {

    private static final int LOCK_THRESHOLD = 5;
    private static final int LOCK_MINUTES = 30;

    private final WaybillMapper waybillMapper;

    /** 一次错码的结果：累计次数、是否已锁定、还剩几次机会。 */
    public record FailureResult(int failCount, boolean locked, int remainingAttempts) {
    }

    /** 记录一次错误；达到 5 次时锁定 30 分钟。 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FailureResult recordFailure(String waybillId, int currentFailCount) {
        int fails = currentFailCount + 1;
        waybillMapper.incrementReceiverCodeFail(waybillId);
        boolean locked = fails >= LOCK_THRESHOLD;
        if (locked) {
            waybillMapper.lockReceiverCode(waybillId, LocalDateTime.now().plusMinutes(LOCK_MINUTES));
        }
        return new FailureResult(fails, locked, Math.max(0, LOCK_THRESHOLD - fails));
    }
}
