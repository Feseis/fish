package me.feseis.fish.payment.api;

/**
 * 支付服务内部接口路径。服务间调用一律走 /internal 前缀。
 */
public final class PaymentApiPaths {

    public static final String CREATE_INTERNAL = "/payment/internal/orders";

    /** 业务终止（运单取消或退回）：关闭待支付单，已支付单建全额退款。 */
    public static final String BIZ_TERMINATED = "/payment/internal/biz-terminated";

    /** 理赔赔付单：模拟渠道即时打款，按理赔单号幂等。 */
    public static final String CLAIM_PAYOUT = "/payment/internal/claim-payout";

    private PaymentApiPaths() {
    }
}
