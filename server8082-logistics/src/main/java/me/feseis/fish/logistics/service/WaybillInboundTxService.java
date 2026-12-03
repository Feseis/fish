package me.feseis.fish.logistics.service;

import java.time.LocalDateTime;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.state.WaybillEvent;
import me.feseis.fish.logistics.state.WaybillState;
import me.feseis.fish.logistics.state.WaybillStateMachine;
import me.feseis.fish.logistics.vo.waybill.WaybillInboundRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 单票入站事务。独立 Bean + REQUIRES_NEW，保证一票失败不拖累同批其他票。
 */
@Service
@RequiredArgsConstructor
public class WaybillInboundTxService {

    private static final int STATUS_PICKED = 2;
    private static final int STATUS_IN_TRANSIT = 3;
    private static final int STATUS_INBOUND = 10;

    private static final int OP_SYSTEM = 1;
    private static final int TRACE_INBOUND = 14;

    private final HandoverMapper handoverMapper;
    private final WaybillMapper waybillMapper;
    private final WaybillTraceService traceService;
    private final WaybillCancelService waybillCancelService;
    private final WaybillStateMachine stateMachine;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public WaybillInboundRespVO.Accepted inboundOne(SiteOptionRow site,
                                                     String waybillNo,
                                                     LocalDateTime occurredAt) {
        WaybillRow waybill = waybillMapper.findByNoForUpdate(waybillNo)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_NOT_FOUND));
        if (waybill.getCurrentSiteId() == null) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单尚未揽收");
        }
        if (!waybill.getCurrentSiteId().equals(site.getSiteId())) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单不在该网点");
        }
        if (handoverMapper.countLoadedActiveItem(waybill.getWaybillId()) > 0) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                    "运单已装车或已发车，尚未到达，不能入站");
        }

        int status = waybill.getStatus();
        if (status == STATUS_INBOUND) {
            WaybillState current = WaybillState.of(waybill);
            // 已入站的运单若存在待生效取消，重复入站时直接收敛，避免永久停留在“取消处理中”
            Optional<WaybillState> cancelled = waybillCancelService.applyPending(
                    waybill, current, site.getSiteId(), occurredAt);
            if (cancelled.isPresent()) {
                WaybillState state = cancelled.get();
                return new WaybillInboundRespVO.Accepted(
                        waybill.getWaybillNo(), waybill.getWaybillId(),
                        state.status(), state.bizStatus(), false);
            }
            return new WaybillInboundRespVO.Accepted(
                    waybill.getWaybillNo(), waybill.getWaybillId(),
                    current.status(), current.bizStatus(), true);
        }
        if (status != STATUS_PICKED && status != STATUS_IN_TRANSIT) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单当前状态不允许入站");
        }

        // 先完成入站，再执行待生效取消；保证取消生效时运单已在 10已入站
        WaybillState inbound = stateMachine.fire(waybill, WaybillEvent.INBOUND);
        traceService.write(waybill.getWaybillId(), OP_SYSTEM, null, "系统",
                TRACE_INBOUND, inbound, site.getSiteId(), occurredAt);

        Optional<WaybillState> cancelled = waybillCancelService.applyPending(
                waybill, inbound, site.getSiteId(), occurredAt);
        WaybillState result = cancelled.orElse(inbound);

        return new WaybillInboundRespVO.Accepted(
                waybill.getWaybillNo(), waybill.getWaybillId(),
                result.status(), result.bizStatus(), false);
    }
}
