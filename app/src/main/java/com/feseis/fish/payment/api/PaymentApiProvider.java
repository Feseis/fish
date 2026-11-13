package com.feseis.fish.payment.api;

import android.content.Context;

/**
 * 支付接口唯一出口。地址由认证服务主机派生，端口固定 8083。
 */
public final class PaymentApiProvider {

    private static PaymentApi instance;

    private PaymentApiProvider() {
    }

    public static PaymentApi get(Context context) {
        if (instance == null) {
            instance = new HttpPaymentApi(context.getApplicationContext());
        }
        return instance;
    }
}
