package com.feseis.fish.payment.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.payment.model.PaymentOrder;

import java.util.List;

/**
 * 支付服务接口：查未终结支付单、模拟支付。
 */
public interface PaymentApi {

    void findByBiz(int bizType, String bizId, ApiCallback<List<PaymentOrder>> callback);

    void mockPay(String paymentId, ApiCallback<PaymentOrder> callback);

    /** 支付宝主动查单，已支付则入账。 */
    void sync(String paymentId, ApiCallback<PaymentOrder> callback);

    /** 切换支付渠道，返回新建的支付单。 */
    void switchChannel(String paymentId, int payChannel, ApiCallback<PaymentOrder> callback);

    /** 获取支付宝 App 支付签名串。 */
    void appPay(String paymentId, ApiCallback<String> callback);

    /** 支付单详情，用于按 paymentId 打开收银台。 */
    void findById(String paymentId, ApiCallback<PaymentOrder> callback);

    /** 退回运费欠费列表，按寄件手机号查询。 */
    void arrears(String phone, ApiCallback<java.util.List<PaymentOrder>> callback);
}
