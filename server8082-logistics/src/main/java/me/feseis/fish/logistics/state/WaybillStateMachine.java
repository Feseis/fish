package me.feseis.fish.logistics.state;

import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.WaybillStateMapper;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import org.springframework.stereotype.Component;

/**
 * 运单状态迁移唯一入口（D-106）。服务只触发事件，四维目标状态与副作用分离：
 * 本类只写四维状态，轨迹、取消单、退回单、支付事件由调用方在同一事务内完成。
 */
@Component
public class WaybillStateMachine {

    private final WaybillStateMapper stateMapper;

    public WaybillStateMachine(WaybillStateMapper stateMapper) {
        WaybillTransitionTable.validate();
        this.stateMapper = stateMapper;
    }

    /**
     * 按规则表迁移，并用四维来源状态做条件更新，避免并发覆盖。
     *
     * @return 迁移后的状态；调用方据此写轨迹
     */
    public WaybillState fire(WaybillRow waybill, WaybillEvent event) {
        return fire(WaybillState.of(waybill), waybill.getWaybillId(), event,
                WaybillTransitionTable.VARIANT_NONE);
    }

    public WaybillState fire(WaybillRow waybill, WaybillEvent event, String variant) {
        return fire(WaybillState.of(waybill), waybill.getWaybillId(), event, variant);
    }

    /** 入站后再执行取消生效等场景：来源状态由上一个事件返回，不再回读运单行。 */
    public WaybillState fire(WaybillState from, String waybillId, WaybillEvent event, String variant) {
        TransitionRule rule = WaybillTransitionTable.find(event, variant, from)
                .orElseThrow(() -> BizException.of(ErrorCode.WAYBILL_STATUS_INVALID,
                        "运单当前状态不允许该操作"));
        WaybillState to = rule.to();
        int updated = stateMapper.updateState(waybillId,
                from.status(), from.bizStatus(), from.exceptionStatus(), from.routeDirection(),
                to.status(), to.bizStatus(), to.exceptionStatus(), to.routeDirection());
        if (updated != 1) {
            throw BizException.of(ErrorCode.WAYBILL_STATUS_INVALID, "运单状态已变更，请刷新后重试");
        }
        return to;
    }
}
