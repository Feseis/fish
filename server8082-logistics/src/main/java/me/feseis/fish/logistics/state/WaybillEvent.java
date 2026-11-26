package me.feseis.fish.logistics.state;

/**
 * 运单状态迁移事件。服务只能触发事件，目标状态由规则表决定。
 */
public enum WaybillEvent {
    /** 核验揽收 */
    PICKUP,
    /** 网点入站 */
    INBOUND,
    /** 装车离开网点 */
    LOAD,
    /** 交接单到达 */
    ARRIVE,
    /** 开始派送 */
    START_DELIVERY,
    /** 签收 */
    SIGN,
    /** 投递失败 */
    DELIVER_FAIL,
    /** 取消受理 */
    CANCEL,
    /** 待生效取消生效 */
    CANCEL_EFFECT,
    /** 退回签收 */
    RETURN_SIGN,
    /** 标记异常 */
    EXCEPTION_MARK,
    /** 解除异常 */
    EXCEPTION_RESOLVE
}
