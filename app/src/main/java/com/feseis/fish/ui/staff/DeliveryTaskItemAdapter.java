package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.DeliveryTaskItem;
import com.feseis.fish.ui.orders.WaybillUi;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * 派送任务清单：每票展示运单号、收件人、地址与处理结果。
 */
public class DeliveryTaskItemAdapter
        extends RecyclerView.Adapter<DeliveryTaskItemAdapter.Holder> {

    public interface Listener {
        void onClick(DeliveryTaskItem item);
    }

    private final List<DeliveryTaskItem> items = new ArrayList<>();
    private final Listener listener;

    public DeliveryTaskItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<DeliveryTaskItem> data) {
        this.items.clear();
        if (data != null) {
            this.items.addAll(data);
        }
        this.notifyDataSetChanged();
    }

    /** 就地刷新单票，避免整页 reload。 */
    public void updateItem(String waybillId) {
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).getWaybillId().equals(waybillId)) {
                this.notifyItemChanged(i);
                return;
            }
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_delivery_task_item, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DeliveryTaskItem item = this.items.get(position);
        holder.sortView.setText(holder.itemView.getContext().getString(
                R.string.delivery_task_item_sort, item.getSortNo()));
        holder.waybillView.setText(item.getWaybillNo());
        holder.receiverView.setText(item.getReceiverName() + "  " + item.getReceiverPhone());
        holder.addressView.setText(item.getReceiverAddress());
        holder.infoView.setText(holder.itemView.getContext().getString(
                R.string.delivery_task_item_weight,
                item.getItemName(), String.valueOf(item.getItemWeight())));

        boolean returning = item.isReturn();
        boolean pending = item.isPending();
        holder.typeView.setVisibility(returning ? View.VISIBLE : View.GONE);

        String resultName = item.getResultName();
        if (returning && item.isSigned()) {
            holder.resultView.setText(R.string.delivery_task_item_returned);
        } else if (returning && item.isFailed()) {
            holder.resultView.setText(R.string.delivery_task_item_return_failed);
        } else if (resultName != null && !resultName.trim().isEmpty()) {
            holder.resultView.setText(resultName);
        } else if (item.isSigned()) {
            holder.resultView.setText(R.string.delivery_task_item_signed);
        } else if (item.isFailed()) {
            holder.resultView.setText(R.string.delivery_task_item_failed);
        } else if (item.isSkipped()) {
            holder.resultView.setText(R.string.delivery_task_item_skipped);
        } else {
            holder.resultView.setText(R.string.delivery_task_item_pending);
        }
        int resultColor = item.isFailed()
                ? R.color.fish_error_text
                : item.isSkipped() ? R.color.fish_warning_text
                : pending ? R.color.fish_text_secondary : R.color.fish_success_text;
        holder.resultView.setTextColor(ContextCompat.getColor(
                holder.itemView.getContext(), resultColor));

        holder.actionView.setText(returning
                ? R.string.delivery_task_item_action_return
                : R.string.delivery_task_item_action_sign);

        ((MaterialCardView) holder.itemView).setCardBackgroundColor(ContextCompat.getColor(
                holder.itemView.getContext(),
                pending ? R.color.white : R.color.fish_page_bg));
        holder.actionView.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.actionView.setOnClickListener(pending
                ? v -> this.listener.onClick(item) : null);

        String finishedAt = item.getFinishedAt();
        boolean hasFinished = finishedAt != null && !finishedAt.isEmpty();
        holder.finishedView.setVisibility(hasFinished ? View.VISIBLE : View.GONE);
        if (hasFinished) {
            holder.finishedView.setText(holder.itemView.getContext().getString(
                    R.string.delivery_task_finished_format,
                    WaybillUi.formatTime(finishedAt)));
        }
        holder.itemView.setOnClickListener(v -> this.listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView sortView;
        private final TextView waybillView;
        private final TextView typeView;
        private final TextView resultView;
        private final TextView receiverView;
        private final TextView addressView;
        private final TextView infoView;
        private final TextView finishedView;
        private final TextView actionView;

        Holder(View itemView) {
            super(itemView);
            this.sortView = itemView.findViewById(R.id.tv_task_item_sort);
            this.waybillView = itemView.findViewById(R.id.tv_task_item_waybill_no);
            this.typeView = itemView.findViewById(R.id.tv_task_item_type);
            this.resultView = itemView.findViewById(R.id.tv_task_item_result);
            this.receiverView = itemView.findViewById(R.id.tv_task_item_receiver);
            this.addressView = itemView.findViewById(R.id.tv_task_item_address);
            this.infoView = itemView.findViewById(R.id.tv_task_item_info);
            this.finishedView = itemView.findViewById(R.id.tv_task_item_finished);
            this.actionView = itemView.findViewById(R.id.tv_task_item_action);
        }
    }
}
