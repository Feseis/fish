package com.feseis.fish.logistics.api;

import android.content.Context;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.logistics.model.BatchDeliveryResult;
import com.feseis.fish.logistics.model.DeliveryTask;

import java.util.List;

/**
 * 派送任务的 HTTP 实现，转发到 LogisticsApi 的 staff 接口。
 */
public final class HttpDeliveryTaskApi implements DeliveryTaskApi {

    private final LogisticsApi api;

    public HttpDeliveryTaskApi(Context context) {
        this.api = LogisticsApiProvider.get(context);
    }

    @Override
    public void listTasks(ApiCallback<List<DeliveryTask>> callback) {
        this.api.listDeliveryTasks(callback);
    }

    @Override
    public void getTask(String deliveryTaskId, ApiCallback<DeliveryTask> callback) {
        this.api.getDeliveryTask(deliveryTaskId, callback);
    }

    @Override
    public void startTask(String deliveryTaskId, ApiCallback<Void> callback) {
        this.api.startDeliveryTask(deliveryTaskId, callback);
    }

    @Override
    public void finishTask(String deliveryTaskId, ApiCallback<Void> callback) {
        this.api.finishDeliveryTask(deliveryTaskId, callback);
    }

    @Override
    public void batchDeliver(String deliveryTaskId, ApiCallback<BatchDeliveryResult> callback) {
        this.api.batchDeliver(deliveryTaskId, callback);
    }

    @Override
    public void sign(String waybillId, int signType, String signName, String signPhone,
                     String receiverCode, ApiCallback<Void> callback) {
        this.api.deliver(waybillId, signType, signName, signPhone, receiverCode, callback);
    }

    @Override
    public void fail(String waybillId, ApiCallback<Void> callback) {
        this.api.deliverFail(waybillId, callback);
    }

    @Override
    public void returnSign(String waybillId, ApiCallback<Void> callback) {
        this.api.returnSign(waybillId, callback);
    }
}
