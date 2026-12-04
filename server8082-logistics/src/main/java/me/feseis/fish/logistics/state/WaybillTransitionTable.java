package me.feseis.fish.logistics.state;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 状态迁移唯一规则表（D-106）。服务不得自行判断状态，必须经 {@link WaybillStateMachine} 查表。
 * 规则按轮次逐步补齐；当前已覆盖揽收、入站、装车、开始派送、签收、取消、异常。
 * 到达与投递失败不改变 `status`，只更新位置或写轨迹，不经过本表。
 */
public final class WaybillTransitionTable {

    /** 取消时仍在寄件网点：只看不退回。 */
    public static final String VARIANT_ORIGIN = "origin";
    /** 取消时已离开寄件网点：转退回中。 */
    public static final String VARIANT_RETURN = "return";
    /** 无分叉目标的事件使用空分叉。 */
    public static final String VARIANT_NONE = "";

    private static final Set<Integer> STATUSES = Set.of(1, 2, 3, 10, 4, 5);
    private static final Set<Integer> BIZ_STATUSES = Set.of(0, 1, 2, 3);
    private static final Set<Integer> EXCEPTION_STATUSES = Set.of(0, 1);
    private static final Set<Integer> ROUTE_DIRECTIONS = Set.of(1, 2);

    private static final int TERMINAL_SIGNED = 5;
    private static final Set<Integer> TERMINAL_BIZ_STATUSES = Set.of(1, 3);

    private static final List<TransitionRule> RULES = List.of(
            rule(WaybillEvent.PICKUP, state(1, 0, 0, 1), state(2, 0, 0, 1)),
            rule(WaybillEvent.INBOUND, state(2, 0, 0, 1), state(10, 0, 0, 1)),
            rule(WaybillEvent.INBOUND, state(3, 0, 0, 1), state(10, 0, 0, 1)),
            rule(WaybillEvent.LOAD, state(10, 0, 0, 1), state(3, 0, 0, 1)),
            rule(WaybillEvent.START_DELIVERY, state(10, 0, 0, 1), state(4, 0, 0, 1)),
            rule(WaybillEvent.SIGN, state(4, 0, 0, 1), state(5, 0, 0, 1)),
            // 立即取消：寄件网点只置 biz=1；其他网点转退回中
            rule(WaybillEvent.CANCEL, VARIANT_ORIGIN, state(1, 0, 0, 1), state(1, 1, 0, 1)),
            rule(WaybillEvent.CANCEL, VARIANT_ORIGIN, state(2, 0, 0, 1), state(2, 1, 0, 1)),
            rule(WaybillEvent.CANCEL, VARIANT_ORIGIN, state(10, 0, 0, 1), state(10, 1, 0, 1)),
            rule(WaybillEvent.CANCEL, VARIANT_RETURN, state(2, 0, 0, 1), state(2, 2, 0, 2)),
            rule(WaybillEvent.CANCEL, VARIANT_RETURN, state(10, 0, 0, 1), state(10, 2, 0, 2)),
            // 待生效取消在下一站入站后生效
            rule(WaybillEvent.CANCEL_EFFECT, VARIANT_ORIGIN, state(10, 0, 0, 1), state(10, 1, 0, 1)),
            rule(WaybillEvent.CANCEL_EFFECT, VARIANT_RETURN, state(10, 0, 0, 1), state(10, 2, 0, 2)),
            // 异常独立标记，不改运输阶段
            rule(WaybillEvent.EXCEPTION_MARK, state(1, 0, 0, 1), state(1, 0, 1, 1)),
            rule(WaybillEvent.EXCEPTION_MARK, state(2, 0, 0, 1), state(2, 0, 1, 1)),
            rule(WaybillEvent.EXCEPTION_MARK, state(10, 0, 0, 1), state(10, 0, 1, 1)),
            // 运输中、派送中也可登记丢件，异常标记不改变运输阶段
            rule(WaybillEvent.EXCEPTION_MARK, state(3, 0, 0, 1), state(3, 0, 1, 1)),
            rule(WaybillEvent.EXCEPTION_MARK, state(4, 0, 0, 1), state(4, 0, 1, 1)),
            rule(WaybillEvent.EXCEPTION_RESOLVE, state(1, 0, 1, 1), state(1, 0, 0, 1)),
            rule(WaybillEvent.EXCEPTION_RESOLVE, state(2, 0, 1, 1), state(2, 0, 0, 1)),
            rule(WaybillEvent.EXCEPTION_RESOLVE, state(10, 0, 1, 1), state(10, 0, 0, 1)),
            rule(WaybillEvent.EXCEPTION_RESOLVE, state(3, 0, 1, 1), state(3, 0, 0, 1)),
            rule(WaybillEvent.EXCEPTION_RESOLVE, state(4, 0, 1, 1), state(4, 0, 0, 1)),
            // 退回路径：装车、下一站入站、退回签收；运输阶段与正向共用同一套取值
            rule(WaybillEvent.LOAD, state(10, 2, 0, 2), state(3, 2, 0, 2)),
            rule(WaybillEvent.INBOUND, state(3, 2, 0, 2), state(10, 2, 0, 2)),
            // 退回运单停留在寄件网点（未装车）时直接退回签收
            rule(WaybillEvent.RETURN_SIGN, state(2, 2, 0, 2), state(2, 3, 0, 2)),
            rule(WaybillEvent.RETURN_SIGN, state(10, 2, 0, 2), state(10, 3, 0, 2)));

    private WaybillTransitionTable() {
    }

    public static Optional<TransitionRule> find(WaybillEvent event, String variant, WaybillState from) {
        String safeVariant = variant == null ? VARIANT_NONE : variant;
        return RULES.stream()
                .filter(rule -> rule.event() == event
                        && rule.variant().equals(safeVariant)
                        && rule.matches(from))
                .findFirst();
    }

    /** 启动校验：四维值域合法、同一事件+分叉+来源唯一、迁移不原地打转、非终态可达状态必须有出边。 */
    public static void validate() {
        Set<String> keys = new HashSet<>();
        Set<WaybillState> fromStates = new HashSet<>();
        Set<WaybillState> toStates = new HashSet<>();
        for (TransitionRule rule : RULES) {
            checkState(rule.from(), rule);
            checkState(rule.to(), rule);
            if (rule.from().equals(rule.to())) {
                throw new IllegalStateException("状态迁移无效（来源与目标相同）：" + rule);
            }
            String key = rule.event() + "|" + rule.variant() + "@" + rule.from();
            if (!keys.add(key)) {
                throw new IllegalStateException("状态迁移规则重复：" + key);
            }
            fromStates.add(rule.from());
            toStates.add(rule.to());
        }
        for (WaybillState state : toStates) {
            if (!isTerminal(state) && !fromStates.contains(state)) {
                throw new IllegalStateException("状态迁移存在死胡同（非终态无可达出边）：" + state);
            }
        }
    }

    /** 终态：已签收、已取消、已退回；其余状态都应可继续迁移。 */
    private static boolean isTerminal(WaybillState state) {
        return state.status() == TERMINAL_SIGNED
                || TERMINAL_BIZ_STATUSES.contains(state.bizStatus());
    }

    private static void checkState(WaybillState state, TransitionRule rule) {
        if (!STATUSES.contains(state.status())
                || !BIZ_STATUSES.contains(state.bizStatus())
                || !EXCEPTION_STATUSES.contains(state.exceptionStatus())
                || !ROUTE_DIRECTIONS.contains(state.routeDirection())) {
            throw new IllegalStateException("状态迁移规则含非法状态：" + rule);
        }
    }

    private static TransitionRule rule(WaybillEvent event, WaybillState from, WaybillState to) {
        return new TransitionRule(event, VARIANT_NONE, from, to);
    }

    private static TransitionRule rule(WaybillEvent event, String variant,
                                       WaybillState from, WaybillState to) {
        return new TransitionRule(event, variant, from, to);
    }

    private static WaybillState state(int status, int bizStatus, int exceptionStatus, int routeDirection) {
        return new WaybillState(status, bizStatus, exceptionStatus, routeDirection);
    }
}
