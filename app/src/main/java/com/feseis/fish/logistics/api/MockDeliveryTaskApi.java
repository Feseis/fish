package com.feseis.fish.logistics.api;

import android.os.Handler;
import android.os.Looper;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.model.BatchDeliveryResult;
import com.feseis.fish.logistics.model.DeliveryTask;
import com.feseis.fish.logistics.model.DeliveryTaskItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 纯前端阶段的派送任务假后端：两张固定任务，内存状态可流转。
 * 收件码任意 6 位数字通过，000000 用于演示失败。
 */
public final class MockDeliveryTaskApi implements DeliveryTaskApi {

    public static final String MOCK_ERROR_RECEIVER_CODE = "000000";

    private static final long RESPONSE_DELAY_MS = 300L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<DeliveryTask> tasks = new ArrayList<>();

    public MockDeliveryTaskApi() {
        this.reset();
    }

    /** 恢复两张初始任务，便于反复演示。 */
    public void reset() {
        this.tasks.clear();
        this.tasks.add(this.buildPendingTask());
        this.tasks.add(this.buildDeliveringTask());
    }

    @Override
    public void listTasks(ApiCallback<List<DeliveryTask>> callback) {
        this.reply(ApiResult.success(new ArrayList<>(this.tasks)), callback);
    }

    @Override
    public void getTask(String deliveryTaskId, ApiCallback<DeliveryTask> callback) {
        DeliveryTask task = this.findTask(deliveryTaskId);
        if (task == null) {
            this.reply(MockDeliveryTaskApi.<DeliveryTask>failure(
                    AuthError.NOT_FOUND, "派送任务不存在"), callback);
            return;
        }
        this.reply(ApiResult.success(task), callback);
    }

    @Override
    public void startTask(String deliveryTaskId, ApiCallback<Void> callback) {
        DeliveryTask task = this.findTask(deliveryTaskId);
        if (task == null) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.NOT_FOUND, "派送任务不存在"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_PENDING) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "当前任务状态不能开始派送"), callback);
            return;
        }
        task.setStatus(DeliveryTask.STATUS_DELIVERING, "派送中");
        task.setStartedAt(now());
        this.reply(ApiResult.<Void>success(null), callback);
    }

    @Override
    public void finishTask(String deliveryTaskId, ApiCallback<Void> callback) {
        DeliveryTask task = this.findTask(deliveryTaskId);
        if (task == null) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.NOT_FOUND, "派送任务不存在"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "当前任务状态不能结束"), callback);
            return;
        }
        // 结束任务时失败票随任务释放，不再阻塞后续派送。
        task.setStatus(DeliveryTask.STATUS_COMPLETED, "已完成");
        task.setCompletedAt(now());
        this.reply(ApiResult.<Void>success(null), callback);
    }

    @Override
    public void batchDeliver(String deliveryTaskId, ApiCallback<BatchDeliveryResult> callback) {
        DeliveryTask task = this.findTask(deliveryTaskId);
        if (task == null) {
            this.reply(MockDeliveryTaskApi.<BatchDeliveryResult>failure(
                    AuthError.NOT_FOUND, "派送任务不存在"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            this.reply(MockDeliveryTaskApi.<BatchDeliveryResult>failure(
                    AuthError.INVALID_PARAM, "当前任务状态不能一键派送"), callback);
            return;
        }
        int signed = 0;
        for (DeliveryTaskItem item : task.getItems()) {
            if (!item.isPending()) {
                continue;
            }
            if (item.isReturn()) {
                item.markReturned(now());
            } else {
                item.markSigned(now());
            }
            signed++;
        }
        task.recomputeProgress();
        task.setStatus(DeliveryTask.STATUS_COMPLETED, "已完成");
        task.setCompletedAt(now());
        this.reply(ApiResult.success(new BatchDeliveryResult(signed, 0, 0, true)), callback);
    }

    @Override
    public void sign(String waybillId, int signType, String signName, String signPhone,
                     String receiverCode, ApiCallback<Void> callback) {
        DeliveryTask task = this.findTaskOfItem(waybillId);
        DeliveryTaskItem item = task == null ? null : this.findItem(task, waybillId);
        if (task == null || item == null) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.NOT_FOUND, "运单不在当前派送任务中"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "任务尚未开始派送"), callback);
            return;
        }
        if (!item.isPending()) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "该运单已处理"), callback);
            return;
        }
        if (receiverCode == null || !receiverCode.matches("\\d{6}")) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "请输入 6 位收件码"), callback);
            return;
        }
        if (MOCK_ERROR_RECEIVER_CODE.equals(receiverCode)) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "收件码错误"), callback);
            return;
        }
        if (signType == 2 && (isBlank(signName) || isBlank(signPhone))) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "请填写代收人姓名与手机号"), callback);
            return;
        }
        item.markSigned(now());
        task.recomputeProgress();
        if (task.getSignedItems() == task.getTotalItems()) {
            task.setStatus(DeliveryTask.STATUS_COMPLETED, "已完成");
            task.setCompletedAt(now());
        }
        this.reply(ApiResult.<Void>success(null), callback);
    }

    @Override
    public void fail(String waybillId, ApiCallback<Void> callback) {
        DeliveryTask task = this.findTaskOfItem(waybillId);
        DeliveryTaskItem item = task == null ? null : this.findItem(task, waybillId);
        if (task == null || item == null) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.NOT_FOUND, "运单不在当前派送任务中"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "任务尚未开始派送"), callback);
            return;
        }
        if (!item.isPending()) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "该运单已处理"), callback);
            return;
        }
        if (item.isReturn()) {
            item.markReturnFailed(now());
        } else {
            item.markFailed(now());
        }
        task.recomputeProgress();
        this.reply(ApiResult.<Void>success(null), callback);
    }

    @Override
    public void returnSign(String waybillId, ApiCallback<Void> callback) {
        DeliveryTask task = this.findTaskOfItem(waybillId);
        DeliveryTaskItem item = task == null ? null : this.findItem(task, waybillId);
        if (task == null || item == null) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.NOT_FOUND, "运单不在当前派送任务中"), callback);
            return;
        }
        if (!item.isReturn()) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "该运单不是退回件"), callback);
            return;
        }
        if (task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "任务尚未开始派送"), callback);
            return;
        }
        if (!item.isPending()) {
            this.reply(MockDeliveryTaskApi.<Void>failure(
                    AuthError.INVALID_PARAM, "该运单已处理"), callback);
            return;
        }
        item.markReturned(now());
        task.recomputeProgress();
        if (task.getSignedItems() == task.getTotalItems()) {
            task.setStatus(DeliveryTask.STATUS_COMPLETED, "已完成");
            task.setCompletedAt(now());
        }
        this.reply(ApiResult.<Void>success(null), callback);
    }

    private DeliveryTask findTask(String deliveryTaskId) {
        for (DeliveryTask task : this.tasks) {
            if (task.getDeliveryTaskId().equals(deliveryTaskId)) {
                return task;
            }
        }
        return null;
    }

    private DeliveryTask findTaskOfItem(String waybillId) {
        for (DeliveryTask task : this.tasks) {
            if (this.findItem(task, waybillId) != null) {
                return task;
            }
        }
        return null;
    }

    private DeliveryTaskItem findItem(DeliveryTask task, String waybillId) {
        if (task == null) {
            return null;
        }
        for (DeliveryTaskItem item : task.getItems()) {
            if (item.getWaybillId().equals(waybillId)) {
                return item;
            }
        }
        return null;
    }

    private DeliveryTask buildPendingTask() {
        List<DeliveryTaskItem> items = new ArrayList<>();
        items.add(pendingItem("mock-wb-1001", "FY202612070001", 1,
                "李娜", "13800138001", "浙江省杭州市西湖区文三路 100 号 3 幢 501 室",
                "文件", 0.5));
        items.add(pendingItem("mock-wb-1002", "FY202612070002", 2,
                "王强", "13800138002", "浙江省杭州市西湖区学院路 58 号 2 单元 802 室",
                "衣物", 1.2));
        items.add(pendingItem("mock-wb-1003", "FY202612070003", 3,
                "赵敏", "13800138003", "浙江省杭州市拱墅区莫干山路 219 号 6 楼",
                "数码配件", 0.8));
        items.add(pendingItem("mock-wb-1004", "FY202612070004", 4,
                "陈杰", "13800138004", "浙江省杭州市拱墅区湖墅南路 66 号 1 幢 302 室",
                "书籍", 2.1));
        items.add(pendingItem("mock-wb-1005", "FY202612070005", 5,
                "周婷", "13800138005", "浙江省杭州市西湖区古墩路 388 号 9 幢 1102 室",
                "生活用品", 1.6));
        return new DeliveryTask("mock-task-0001", "DT20261207001", "SITE-HZ-001",
                "mock-courier-01", "张伟", "13800000001", "西湖区 / 拱墅区",
                DeliveryTask.STATUS_PENDING, "待派送", items.size(), 0, 0,
                "2026-12-07T08:30:00", "", "", items);
    }

    private DeliveryTask buildDeliveringTask() {
        List<DeliveryTaskItem> items = new ArrayList<>();
        items.add(signedItem("mock-wb-2001", "FY202612070101", 1,
                "刘洋", "13900139001", "浙江省杭州市滨江区江南大道 128 号 2 幢 601 室",
                "文件", 0.3, "2026-12-07T09:12:00"));
        items.add(signedItem("mock-wb-2002", "FY202612070102", 2,
                "孙丽", "13900139002", "浙江省杭州市滨江区滨盛路 1509 号 5 幢 1803 室",
                "礼品", 1.1, "2026-12-07T09:20:00"));
        items.add(failedItem("mock-wb-2003", "FY202612070103", 3,
                "马超", "13900139003", "浙江省杭州市萧山区金城路 66 号 3 单元 402 室",
                "小家电", 2.4, "2026-12-07T09:28:00"));
        items.add(signedItem("mock-wb-2004", "FY202612070104", 4,
                "吴静", "13900139004", "浙江省杭州市萧山区市心中路 818 号 7 楼",
                "文件", 0.6, "2026-12-07T09:35:00"));
        items.add(pendingItem("mock-wb-2005", "FY202612070105", 5,
                "郑凯", "13900139005", "浙江省杭州市滨江区江陵路 2028 号 4 幢 1201 室",
                "鞋服", 1.8));
        items.add(pendingItem("mock-wb-2006", "FY202612070106", 6,
                "冯雪", "13900139006", "浙江省杭州市萧山区宁围街道振宁路 18 号",
                "生鲜", 3.2));
        items.add(pendingItem("mock-wb-2007", "FY202612070107", 7,
                "何磊", "13900139007", "浙江省杭州市滨江区西兴街道联慧街 88 号",
                "办公用品", 0.9));
        items.add(pendingItem("mock-wb-2008", "FY202612070108", 8,
                "许晴", "13900139008", "浙江省杭州市萧山区北干街道金鸡路 152 号",
                "化妆品", 0.7));
        items.add(pendingReturnItem("mock-wb-2009", "FY202612070109", 9,
                "杭州寄件人", "13900139009", "浙江省杭州市西湖区文三路 200 号 1 幢 101 室",
                "退回件", 0.8));
        DeliveryTask task = new DeliveryTask("mock-task-0002", "DT20261207002", "SITE-HZ-001",
                "mock-courier-01", "张伟", "13800000001", "滨江区 / 萧山区",
                DeliveryTask.STATUS_DELIVERING, "派送中", items.size(), 0, 0,
                "2026-12-07T08:40:00", "2026-12-07T09:00:00", "", items);
        task.recomputeProgress();
        return task;
    }

    private static DeliveryTaskItem pendingItem(String waybillId, String waybillNo, int sortNo,
                                                String receiverName, String receiverPhone,
                                                String receiverAddress, String itemName,
                                                double itemWeight) {
        return new DeliveryTaskItem(waybillId, waybillNo, sortNo, receiverName, receiverPhone,
                receiverAddress, itemName, itemWeight, 1,
                DeliveryTaskItem.ITEM_TYPE_FORWARD, true, null, "", "");
    }

    private static DeliveryTaskItem pendingReturnItem(String waybillId, String waybillNo,
                                                      int sortNo, String receiverName,
                                                      String receiverPhone,
                                                      String receiverAddress, String itemName,
                                                      double itemWeight) {
        return new DeliveryTaskItem(waybillId, waybillNo, sortNo, receiverName, receiverPhone,
                receiverAddress, itemName, itemWeight, 1,
                DeliveryTaskItem.ITEM_TYPE_RETURN, false, null, "", "");
    }

    private static DeliveryTaskItem signedItem(String waybillId, String waybillNo, int sortNo,
                                               String receiverName, String receiverPhone,
                                               String receiverAddress, String itemName,
                                               double itemWeight, String finishedAt) {
        return new DeliveryTaskItem(waybillId, waybillNo, sortNo, receiverName, receiverPhone,
                receiverAddress, itemName, itemWeight, 1,
                DeliveryTaskItem.ITEM_TYPE_FORWARD, true,
                DeliveryTaskItem.RESULT_SIGNED, "已签收", finishedAt);
    }

    private static DeliveryTaskItem failedItem(String waybillId, String waybillNo, int sortNo,
                                               String receiverName, String receiverPhone,
                                               String receiverAddress, String itemName,
                                               double itemWeight, String finishedAt) {
        return new DeliveryTaskItem(waybillId, waybillNo, sortNo, receiverName, receiverPhone,
                receiverAddress, itemName, itemWeight, 1,
                DeliveryTaskItem.ITEM_TYPE_FORWARD, true,
                DeliveryTaskItem.RESULT_FAILED, "投递失败", finishedAt);
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.CHINA)
                .format(new Date());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static <T> ApiResult<T> failure(String code, String message) {
        return ApiResult.failure(new AuthError(code, message));
    }

    private <T> void reply(ApiResult<T> result, ApiCallback<T> callback) {
        if (callback == null) {
            return;
        }
        this.handler.postDelayed(() -> callback.onResult(result), RESPONSE_DELAY_MS);
    }
}
