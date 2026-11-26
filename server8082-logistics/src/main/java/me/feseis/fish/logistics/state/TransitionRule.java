package me.feseis.fish.logistics.state;

/**
 * 一条状态迁移规则：某事件在某四维来源状态下允许迁移到某四维目标状态。
 * variant 用于同一事件、同一来源但有分叉目标的场景（如取消的寄件网点/退回分支）；无分叉时为空串。
 */
public record TransitionRule(WaybillEvent event, String variant, WaybillState from, WaybillState to) {

    public boolean matches(WaybillState state) {
        return from.equals(state);
    }
}
