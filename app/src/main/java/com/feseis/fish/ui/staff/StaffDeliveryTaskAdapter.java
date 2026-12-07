package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.DeliveryTask;
import com.feseis.fish.ui.orders.WaybillUi;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 派送任务列表：任务号、状态、区县汇总、票数与签收进度，整卡点击进入详情。
 */
public class StaffDeliveryTaskAdapter
        extends RecyclerView.Adapter<StaffDeliveryTaskAdapter.Holder> {

    public interface Listener {
        void onClick(DeliveryTask task);
    }

    private final List<DeliveryTask> allItems = new ArrayList<>();
    private final List<DeliveryTask> items = new ArrayList<>();
    private final Listener listener;
    private String query = "";

    public StaffDeliveryTaskAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<DeliveryTask> tasks) {
        this.allItems.clear();
        if (tasks != null) {
            this.allItems.addAll(tasks);
        }
        this.applyFilter();
    }

    /** 本地关键字过滤：任务号 / 区县汇总 / 派送员。 */
    public void filter(String query) {
        this.query = query == null ? "" : query.trim();
        this.applyFilter();
    }

    public int size() {
        return this.items.size();
    }

    public int totalSize() {
        return this.allItems.size();
    }

    private void applyFilter() {
        this.items.clear();
        if (this.query.isEmpty()) {
            this.items.addAll(this.allItems);
        } else {
            String keyword = this.query.toLowerCase(Locale.CHINA);
            for (DeliveryTask task : this.allItems) {
                if (matches(task, keyword)) {
                    this.items.add(task);
                }
            }
        }
        this.notifyDataSetChanged();
    }

    private static boolean matches(DeliveryTask task, String keyword) {
        return contains(task.getDeliveryTaskNo(), keyword)
                || contains(task.getAreaSummary(), keyword)
                || contains(task.getCourierName(), keyword);
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.CHINA).contains(keyword);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff_delivery_task, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DeliveryTask task = this.items.get(position);
        android.content.Context context = holder.itemView.getContext();
        holder.noView.setText(task.getDeliveryTaskNo());
        holder.statusView.setText(task.getStatusName());
        holder.statusView.setTextColor(ContextCompat.getColor(context,
                statusColorRes(task.getStatus())));
        holder.areaView.setText(context.getString(
                R.string.delivery_task_area_format, task.getAreaSummary()));
        holder.courierView.setText(context.getString(
                R.string.delivery_task_courier_format, task.getCourierName()));
        int pending = Math.max(
                task.getTotalItems() - task.getSignedItems() - task.getFailedItems(), 0);
        holder.totalView.setText(context.getString(
                R.string.delivery_task_card_pending_failed_format,
                pending, task.getFailedItems()));
        String startedAt = task.getStartedAt();
        holder.timeView.setText(startedAt != null && !startedAt.isEmpty()
                ? context.getString(R.string.delivery_task_started_format,
                        WaybillUi.formatTime(startedAt))
                : context.getString(R.string.delivery_task_created_format,
                        WaybillUi.formatTime(task.getCreatedAt())));
        int processed = task.getSignedItems() + task.getFailedItems();
        holder.progressView.setText(context.getString(
                R.string.delivery_task_progress_format,
                processed, task.getTotalItems(), task.getFailedItems()));
        holder.progressBar.setMax(Math.max(task.getTotalItems(), 1));
        holder.progressBar.setProgress(processed);
        holder.itemView.setOnClickListener(v -> this.listener.onClick(task));
    }

    /** 任务状态语义色：待派送 warn、派送中 primary、已完成 success、已作废 gray。 */
    private static int statusColorRes(int status) {
        switch (status) {
            case DeliveryTask.STATUS_PENDING:
                return R.color.fish_warning_text;
            case DeliveryTask.STATUS_DELIVERING:
                return R.color.fish_primary;
            case DeliveryTask.STATUS_COMPLETED:
                return R.color.fish_success_text;
            default:
                return R.color.fish_text_secondary;
        }
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView noView;
        private final TextView statusView;
        private final TextView areaView;
        private final TextView courierView;
        private final TextView totalView;
        private final TextView timeView;
        private final TextView progressView;
        private final ProgressBar progressBar;

        Holder(View itemView) {
            super(itemView);
            this.noView = itemView.findViewById(R.id.tv_delivery_task_no);
            this.statusView = itemView.findViewById(R.id.tv_delivery_task_status);
            this.areaView = itemView.findViewById(R.id.tv_delivery_task_area);
            this.courierView = itemView.findViewById(R.id.tv_delivery_task_courier);
            this.totalView = itemView.findViewById(R.id.tv_delivery_task_total);
            this.timeView = itemView.findViewById(R.id.tv_delivery_task_time);
            this.progressView = itemView.findViewById(R.id.tv_delivery_task_progress);
            this.progressBar = itemView.findViewById(R.id.pb_delivery_task);
        }
    }
}
