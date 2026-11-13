package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.Waybill;

import java.util.ArrayList;
import java.util.List;

/**
 * 运单列表适配器。
 */
public class WaybillAdapter extends RecyclerView.Adapter<WaybillAdapter.Holder> {

    public interface OnItemClickListener {
        void onItemClick(Waybill waybill);
    }

    private final List<Waybill> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public WaybillAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Waybill> waybills) {
        this.items.clear();
        if (waybills != null) {
            this.items.addAll(waybills);
        }
        this.notifyDataSetChanged();
    }

    public void append(List<Waybill> waybills) {
        if (waybills == null || waybills.isEmpty()) {
            return;
        }
        int start = this.items.size();
        this.items.addAll(waybills);
        this.notifyItemRangeInserted(start, waybills.size());
    }

    public int size() {
        return this.items.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waybill, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Waybill waybill = this.items.get(position);
        holder.noView.setText(waybill.getWaybillNo());
        holder.statusView.setText(waybill.getStatusName());
        holder.routeView.setText(WaybillUi.cityOf(waybill.getSender())
                + " → " + WaybillUi.cityOf(waybill.getReceiver()));
        holder.payView.setText(WaybillUi.payText(holder.itemView.getContext(),
                waybill.getPayStatus()));
        holder.amountView.setText(WaybillUi.money(waybill.getTotalAmount()));
        holder.timeView.setText(WaybillUi.formatTime(waybill.getCreatedAt()));
        holder.itemView.setOnClickListener(v -> this.listener.onItemClick(waybill));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView noView;
        private final TextView statusView;
        private final TextView routeView;
        private final TextView payView;
        private final TextView amountView;
        private final TextView timeView;

        Holder(View itemView) {
            super(itemView);
            this.noView = itemView.findViewById(R.id.tv_waybill_no);
            this.statusView = itemView.findViewById(R.id.tv_waybill_status);
            this.routeView = itemView.findViewById(R.id.tv_waybill_route);
            this.payView = itemView.findViewById(R.id.tv_waybill_pay);
            this.amountView = itemView.findViewById(R.id.tv_waybill_amount);
            this.timeView = itemView.findViewById(R.id.tv_waybill_time);
        }
    }
}
