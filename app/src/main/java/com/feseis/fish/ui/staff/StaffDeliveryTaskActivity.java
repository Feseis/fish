package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.DeliveryTaskApi;
import com.feseis.fish.logistics.api.DeliveryTaskApiProvider;
import com.feseis.fish.logistics.model.BatchDeliveryResult;
import com.feseis.fish.logistics.model.DeliveryTask;
import com.feseis.fish.logistics.model.DeliveryTaskItem;
import com.feseis.fish.ui.orders.WaybillUi;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 派送任务详情：查看清单、开始派送、逐票签收/投递失败、结束任务。
 */
public class StaffDeliveryTaskActivity extends AppCompatActivity {

    private static final String EXTRA_TASK_ID = "extra_delivery_task_id";

    private DeliveryTaskApi api;
    private String taskId;
    private DeliveryTask task;
    private DeliveryTaskItemAdapter adapter;
    private boolean loading;

    private TextView noView;
    private TextView statusView;
    private TextView areaView;
    private TextView courierView;
    private TextView timeView;
    private TextView progressView;
    private TextView emptyView;
    private TextView remainingView;
    private ProgressBar progressBar;
    private MaterialButton actionButton;
    private RecyclerView recyclerView;

    public static Intent newIntent(Context context, String taskId) {
        Intent intent = new Intent(context, StaffDeliveryTaskActivity.class);
        intent.putExtra(EXTRA_TASK_ID, taskId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_staff_delivery_task);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.staff_delivery_task_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    int pad = Math.round(20 * this.getResources().getDisplayMetrics().density);
                    v.setPadding(systemBars.left + pad, systemBars.top + pad,
                            systemBars.right + pad, systemBars.bottom + pad);
                    return insets;
                });

        if (!SessionStore.get().isLoggedIn()) {
            com.feseis.fish.ui.auth.LoginGate.start(this);
            this.finish();
            return;
        }
        this.api = DeliveryTaskApiProvider.get(this);
        this.taskId = this.getIntent().getStringExtra(EXTRA_TASK_ID);
        this.bindViews();
        if (this.taskId == null || this.taskId.isEmpty()) {
            Toast.makeText(this, this.getString(R.string.delivery_task_load_failed, ""),
                    Toast.LENGTH_LONG).show();
            this.finish();
        }
    }

    private void bindViews() {
        this.findViewById(R.id.tv_delivery_task_back).setOnClickListener(v -> this.finish());
        this.noView = this.findViewById(R.id.tv_delivery_task_detail_no);
        this.statusView = this.findViewById(R.id.tv_delivery_task_detail_status);
        this.areaView = this.findViewById(R.id.tv_delivery_task_detail_area);
        this.courierView = this.findViewById(R.id.tv_delivery_task_detail_courier);
        this.timeView = this.findViewById(R.id.tv_delivery_task_detail_time);
        this.progressView = this.findViewById(R.id.tv_delivery_task_detail_progress);
        this.progressBar = this.findViewById(R.id.pb_delivery_task_detail);
        this.emptyView = this.findViewById(R.id.empty_delivery_task_items);
        this.actionButton = this.findViewById(R.id.btn_delivery_task_action);
        this.actionButton.setOnClickListener(v -> this.onActionClicked());
        this.remainingView = this.findViewById(R.id.tv_delivery_task_remaining);

        this.recyclerView = this.findViewById(R.id.rv_delivery_task_items);
        this.adapter = new DeliveryTaskItemAdapter(this::onItemClicked);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.recyclerView.setAdapter(this.adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.load();
    }

    private void load() {
        if (this.loading || this.taskId == null || this.taskId.isEmpty()) {
            return;
        }
        this.loading = true;
        this.api.getTask(this.taskId, result -> {
            this.loading = false;
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null) {
                Toast.makeText(this,
                        getString(R.string.delivery_task_load_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                this.finish();
                return;
            }
            this.task = result.getData();
            this.renderAll();
        });
    }

    private void renderAll() {
        this.renderHeader();
        this.adapter.submit(this.task.getItems());
        this.renderEmpty();
        this.renderAction();
    }

    private void renderHeader() {
        if (this.task == null) {
            return;
        }
        this.noView.setText(this.task.getDeliveryTaskNo());
        this.statusView.setText(this.task.getStatusName());
        this.areaView.setText(getString(R.string.delivery_task_area_format,
                this.task.getAreaSummary()));
        this.courierView.setText(getString(R.string.delivery_task_courier_format,
                this.task.getCourierName()));
        String startedAt = this.task.getStartedAt();
        if (startedAt != null && !startedAt.isEmpty()) {
            this.timeView.setText(getString(R.string.delivery_task_started_format,
                    WaybillUi.formatTime(startedAt)));
        } else {
            this.timeView.setText(getString(R.string.delivery_task_created_format,
                    WaybillUi.formatTime(this.task.getCreatedAt())));
        }
        int processed = this.processedCount();
        this.progressView.setText(getString(R.string.delivery_task_progress_format,
                processed, this.task.getTotalItems(), this.task.getFailedItems()));
        this.progressBar.setMax(Math.max(this.task.getTotalItems(), 1));
        this.progressBar.setProgress(processed);
        this.renderRemaining();
    }

    /** 顶部提示：派送中显示剩余票数，完成后显示签收/失败汇总。 */
    private void renderRemaining() {
        if (this.remainingView == null) {
            return;
        }
        if (this.task == null) {
            this.remainingView.setVisibility(View.GONE);
            return;
        }
        this.remainingView.setVisibility(View.VISIBLE);
        if (this.task.getStatus() == DeliveryTask.STATUS_COMPLETED) {
            this.remainingView.setTextColor(
                    ContextCompat.getColor(this, R.color.fish_success_text));
            this.remainingView.setText(getString(R.string.delivery_task_summary_format,
                    this.processedCount(), this.returnCount()));
        } else if (this.task.getStatus() == DeliveryTask.STATUS_DELIVERING) {
            this.remainingView.setTextColor(ContextCompat.getColor(this, R.color.fish_primary));
            this.remainingView.setText(getString(R.string.delivery_task_remaining_format,
                    this.pendingCount()));
        } else {
            this.remainingView.setTextColor(
                    ContextCompat.getColor(this, R.color.fish_text_secondary));
            this.remainingView.setText(getString(R.string.delivery_task_remaining_format,
                    this.task.getTotalItems()));
        }
    }

    private void renderAction() {
        if (this.task == null) {
            this.actionButton.setVisibility(View.GONE);
            return;
        }
        if (this.task.getStatus() == DeliveryTask.STATUS_PENDING) {
            this.actionButton.setVisibility(View.VISIBLE);
            this.actionButton.setEnabled(true);
            this.actionButton.setText(R.string.delivery_task_start);
        } else if (this.task.getStatus() == DeliveryTask.STATUS_DELIVERING) {
            this.actionButton.setVisibility(View.VISIBLE);
            this.actionButton.setEnabled(true);
            this.actionButton.setText(R.string.delivery_task_batch_deliver);
        } else {
            this.actionButton.setVisibility(View.GONE);
        }
    }

    private void renderEmpty() {
        boolean empty = this.task == null || this.task.getItems().isEmpty();
        this.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        View recycler = this.findViewById(R.id.rv_delivery_task_items);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void onActionClicked() {
        if (this.task == null) {
            return;
        }
        if (this.task.getStatus() == DeliveryTask.STATUS_PENDING) {
            this.startTask();
        } else if (this.task.getStatus() == DeliveryTask.STATUS_DELIVERING) {
            this.confirmBatchDeliver();
        }
    }

    private void startTask() {
        this.actionButton.setEnabled(false);
        this.actionButton.setText(R.string.delivery_task_submitting);
        this.api.startTask(this.task.getDeliveryTaskId(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess()) {
                this.renderAction();
                Toast.makeText(this,
                        getString(R.string.delivery_task_start_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            this.task.setStatus(DeliveryTask.STATUS_DELIVERING, "派送中");
            this.task.setStartedAt(now());
            this.renderHeader();
            this.renderAction();
            Toast.makeText(this, R.string.delivery_task_start_success,
                    Toast.LENGTH_SHORT).show();
            this.refreshTask();
        });
    }

    private void confirmBatchDeliver() {
        int pending = this.pendingCount();
        if (pending <= 0) {
            // 所有票已有结果但任务仍未结束（例如存在投递失败票），直接走结束任务
            this.finishTask();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.delivery_task_batch_deliver_confirm, pending))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delivery_task_batch_deliver,
                        (dialog, which) -> this.batchDeliver())
                .show();
    }

    private void batchDeliver() {
        this.actionButton.setEnabled(false);
        this.actionButton.setText(R.string.delivery_task_batch_deliver_submitting);
        this.api.batchDeliver(this.task.getDeliveryTaskId(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null) {
                this.renderAction();
                Toast.makeText(this,
                        getString(R.string.delivery_task_batch_deliver_failed,
                                describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            BatchDeliveryResult data = result.getData();
            Toast.makeText(this,
                    getString(R.string.delivery_task_batch_deliver_success,
                            data.getSigned(), data.getSkipped(), data.getFailed()),
                    Toast.LENGTH_LONG).show();
            this.refreshTask();
        });
    }

    /** 全部票已有结果时结束任务；后端已完成则幂等返回。 */
    private void finishTask() {
        if (this.task == null) {
            return;
        }
        this.actionButton.setEnabled(false);
        this.actionButton.setText(R.string.delivery_task_submitting);
        this.api.finishTask(this.task.getDeliveryTaskId(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess()) {
                this.renderAction();
                Toast.makeText(this,
                        getString(R.string.delivery_task_finish_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                this.refreshTask();
                return;
            }
            Toast.makeText(this, R.string.delivery_task_finish_success,
                    Toast.LENGTH_SHORT).show();
            this.task.setStatus(DeliveryTask.STATUS_COMPLETED, "已完成");
            this.task.setCompletedAt(now());
            this.renderAll();
            this.refreshTask();
        });
    }

    /** 操作成功后以服务端详情为准，避免本地猜状态导致“成功后仍显示失败/待处理”。 */
    private void refreshTask() {
        if (this.taskId == null || this.taskId.isEmpty()) {
            return;
        }
        this.api.getTask(this.taskId, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null) {
                return;
            }
            this.task = result.getData();
            this.renderAll();
        });
    }

    private void onItemClicked(DeliveryTaskItem item) {
        if (this.task == null) {
            return;
        }
        if (this.task.getStatus() == DeliveryTask.STATUS_PENDING) {
            Toast.makeText(this, R.string.delivery_task_not_started,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (this.task.getStatus() != DeliveryTask.STATUS_DELIVERING) {
            return;
        }
        if (!item.isPending()) {
            Toast.makeText(this, R.string.delivery_task_already_done,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        this.showActionSheet(item);
    }

    private void showActionSheet(DeliveryTaskItem item) {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View content = this.getLayoutInflater()
                .inflate(R.layout.dialog_delivery_item_action, null);
        TextView title = content.findViewById(R.id.tv_delivery_action_title);
        title.setText(getString(R.string.delivery_task_action_title, item.getWaybillNo()));
        Button signButton = content.findViewById(R.id.btn_delivery_action_sign);
        Button failButton = content.findViewById(R.id.btn_delivery_action_fail);
        if (item.isReturn()) {
            signButton.setText(R.string.delivery_task_action_return_sign);
            failButton.setText(R.string.delivery_task_action_return_fail);
            signButton.setOnClickListener(v -> {
                sheet.dismiss();
                this.confirmReturnSign(item);
            });
        } else {
            signButton.setText(R.string.delivery_task_action_sign);
            failButton.setText(R.string.delivery_task_action_fail);
            signButton.setOnClickListener(v -> {
                sheet.dismiss();
                this.showSignDialog(item);
            });
        }
        failButton.setOnClickListener(v -> {
            sheet.dismiss();
            this.confirmFail(item);
        });
        sheet.setContentView(content);
        sheet.show();
    }

    private void showSignDialog(DeliveryTaskItem item) {
        View content = this.getLayoutInflater().inflate(R.layout.dialog_delivery_sign, null);
        TextInputEditText codeInput = content.findViewById(R.id.et_delivery_receiver_code);
        TextInputEditText nameInput = content.findViewById(R.id.et_delivery_sign_name);
        TextInputEditText phoneInput = content.findViewById(R.id.et_delivery_sign_phone);
        MaterialButtonToggleGroup toggle =
                content.findViewById(R.id.toggle_delivery_sign_type);
        View otherLayout = content.findViewById(R.id.layout_delivery_sign_other);
        View receiverCodeLayout = content.findViewById(R.id.til_delivery_receiver_code);
        if (item.isReturn() || !item.requiresReceiverCode()) {
            receiverCodeLayout.setVisibility(View.GONE);
        }
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                otherLayout.setVisibility(checkedId == R.id.btn_delivery_sign_other
                        ? View.VISIBLE : View.GONE);
            }
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delivery_task_sign_title)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delivery_task_action_sign, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> this.submitSign(item, codeInput, nameInput,
                        phoneInput, toggle, dialog)));
        dialog.show();
    }

    private void submitSign(DeliveryTaskItem item, TextInputEditText codeInput,
                            TextInputEditText nameInput, TextInputEditText phoneInput,
                            MaterialButtonToggleGroup toggle, AlertDialog dialog) {
        String receiverCode = normalizeReceiverCode(codeInput.getText() == null
                ? "" : codeInput.getText().toString());
        if (item.requiresReceiverCode() && !receiverCode.matches("\\d{6}")) {
            Toast.makeText(this, R.string.delivery_task_receiver_code_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        boolean other = toggle.getCheckedButtonId() == R.id.btn_delivery_sign_other;
        int signType = other ? 2 : 1;
        String signName = "";
        String signPhone = "";
        if (other) {
            signName = nameInput.getText() == null
                    ? "" : nameInput.getText().toString().trim();
            signPhone = phoneInput.getText() == null
                    ? "" : phoneInput.getText().toString().trim();
            if (signName.isEmpty() || !signPhone.matches("^1[3-9]\\d{9}$")) {
                Toast.makeText(this, R.string.delivery_task_sign_missing,
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Button confirmButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        confirmButton.setEnabled(false);
        this.api.sign(item.getWaybillId(), signType, signName, signPhone, receiverCode,
                result -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    if (!result.isSuccess()) {
                        if (dialog.isShowing()) {
                            confirmButton.setEnabled(true);
                        }
                        Toast.makeText(this,
                                getString(R.string.delivery_task_sign_failed,
                                        describe(result.getError())),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    dialog.dismiss();
                    item.markSigned(now());
                    this.task.recomputeProgress();
                    this.adapter.updateItem(item.getWaybillId());
                    this.renderHeader();
                    Toast.makeText(this, R.string.delivery_task_sign_success,
                            Toast.LENGTH_SHORT).show();
                    this.scrollToNextPending();
                    this.refreshTask();
                });
    }

    private void confirmReturnSign(DeliveryTaskItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delivery_task_return_confirm_title)
                .setMessage(getString(R.string.delivery_task_return_confirm_message,
                        item.getWaybillNo()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delivery_task_return_confirm,
                        (dialog, which) -> this.submitReturnSign(item))
                .show();
    }

    private void submitReturnSign(DeliveryTaskItem item) {
        this.api.returnSign(item.getWaybillId(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.delivery_task_return_sign_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            item.markReturned(now());
            this.task.recomputeProgress();
            this.adapter.updateItem(item.getWaybillId());
            this.renderHeader();
            Toast.makeText(this, R.string.delivery_task_return_sign_success,
                    Toast.LENGTH_SHORT).show();
            this.scrollToNextPending();
            this.refreshTask();
        });
    }

    private void confirmFail(DeliveryTaskItem item) {
        int messageRes = item.isReturn()
                ? R.string.delivery_task_return_fail_confirm
                : R.string.delivery_task_fail_confirm;
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(messageRes, item.getWaybillNo()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok,
                        (dialog, which) -> this.failItem(item))
                .show();
    }

    private void failItem(DeliveryTaskItem item) {
        this.api.fail(item.getWaybillId(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.delivery_task_fail_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (item.isReturn()) {
                item.markReturnFailed(now());
            } else {
                item.markFailed(now());
            }
            this.task.recomputeProgress();
            this.adapter.updateItem(item.getWaybillId());
            this.renderHeader();
            Toast.makeText(this, item.isReturn()
                            ? R.string.delivery_task_return_fail_success
                            : R.string.delivery_task_fail_success,
                    Toast.LENGTH_SHORT).show();
            this.refreshTask();
        });
    }

    private int pendingCount() {
        int pending = 0;
        for (DeliveryTaskItem item : this.task.getItems()) {
            if (item.isPending()) {
                pending++;
            }
        }
        return pending;
    }

    private int processedCount() {
        int processed = 0;
        for (DeliveryTaskItem item : this.task.getItems()) {
            if (!item.isPending()) {
                processed++;
            }
        }
        return processed;
    }

    /** 已退回票数：退回项已处理且非失败、非异常跳过。 */
    private int returnCount() {
        int returned = 0;
        for (DeliveryTaskItem item : this.task.getItems()) {
            if (item.isReturn() && !item.isPending() && !item.isFailed() && !item.isSkipped()) {
                returned++;
            }
        }
        return returned;
    }

    /** 签收成功后滚动到下一票待处理项，减少手动寻找。 */
    private void scrollToNextPending() {
        if (this.task == null || this.recyclerView == null) {
            return;
        }
        List<DeliveryTaskItem> items = this.task.getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isPending()) {
                int position = i;
                this.recyclerView.post(() -> {
                    RecyclerView.LayoutManager manager = this.recyclerView.getLayoutManager();
                    if (manager instanceof LinearLayoutManager) {
                        ((LinearLayoutManager) manager).scrollToPositionWithOffset(position, 0);
                    }
                });
                return;
            }
        }
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.CHINA)
                .format(new Date());
    }

    /** 收件码统一成 6 位半角数字：去掉空格、全角数字与其他字符。 */
    private static String normalizeReceiverCode(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '０' && c <= '９') {
                c = (char) ('0' + (c - '０'));
            }
            if (c >= '0' && c <= '9') {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
