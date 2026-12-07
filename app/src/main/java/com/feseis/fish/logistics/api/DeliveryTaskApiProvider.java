package com.feseis.fish.logistics.api;

import android.content.Context;

import com.feseis.fish.logistics.api.MockDeliveryTaskApi;

/**
 * 派送任务接口唯一出口。
 * 纯前端阶段 USE_MOCK = true；联调时由 INT 改为 false 并接入 HttpDeliveryTaskApi。
 */
public final class DeliveryTaskApiProvider {

    public static final boolean USE_MOCK = false;

    private static DeliveryTaskApi instance;

    private DeliveryTaskApiProvider() {
    }

    public static DeliveryTaskApi get(Context context) {
        if (instance == null) {
            if (USE_MOCK) {
                instance = new MockDeliveryTaskApi();
            } else {
                instance = new HttpDeliveryTaskApi(context.getApplicationContext());
            }
        }
        return instance;
    }

    /** 恢复 Mock 初始数据；联调模式下无操作。 */
    public static void resetMock() {
        if (instance instanceof MockDeliveryTaskApi) {
            ((MockDeliveryTaskApi) instance).reset();
        }
    }
}
