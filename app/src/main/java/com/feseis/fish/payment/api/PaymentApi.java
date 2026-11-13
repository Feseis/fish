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
}
