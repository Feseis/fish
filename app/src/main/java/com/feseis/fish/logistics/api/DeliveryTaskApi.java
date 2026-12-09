package com.feseis.fish.logistics.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.logistics.model.BatchDeliveryResult;
import com.feseis.fish.logistics.model.DeliveryTask;

import java.util.List;

/**
 * 派送任务接口。纯前端阶段由 MockDeliveryTaskApi 实现，联调时替换为 HTTP 实现。
 */
public interface DeliveryTaskApi {

    void listTasks(ApiCallback<List<DeliveryTask>> callback);

    void getTask(String deliveryTaskId, ApiCallback<DeliveryTask> callback);

    void startTask(String deliveryTaskId, ApiCallback<Void> callback);

    void finishTask(String deliveryTaskId, ApiCallback<Void> callback);

    /** 演示入口：一键签收剩余票并结束任务。 */
    void batchDeliver(String deliveryTaskId, ApiCallback<BatchDeliveryResult> callback);

    /** 签收：signType 1 本人，2 他人代收；receiverCode 为 6 位收件码。 */
    void sign(String waybillId, int signType, String signName, String signPhone,
              String receiverCode, ApiCallback<Void> callback);

    void fail(String waybillId, ApiCallback<Void> callback);

    /** 退回签收：仅退回项可用，退回失败复用 {@link #fail(String, ApiCallback)}。 */
    void returnSign(String waybillId, ApiCallback<Void> callback);
}
