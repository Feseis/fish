package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.ui.orders.WaybillUi;

import java.util.ArrayList;
import java.util.List;

/**
 * 待揽收列表适配器。只展示上门地址，不展示运单号；点击卡片进入核验。
 */
public class StaffPickupAdapter extends RecyclerView.Adapter<StaffPickupAdapter.Holder> {

    public interface Listener {
        void onPickup(Waybill waybill);
    }

    private final List<Waybill> items = new ArrayList<>();
    private final Listener listener;

    public StaffPickupAdapter(Listener listener) {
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
                .inflate(R.layout.item_staff_pickup, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Waybill waybill = this.items.get(position);
        holder.statusView.setText(waybill.getStatusName());
        if (waybill.getSender() != null) {
            holder.senderView.setText(waybill.getSender().getName()
                    + "  " + waybill.getSender().getPhone());
            holder.addressView.setText(waybill.getSender().fullAddress());
        }
        holder.routeView.setText(WaybillUi.cityOf(waybill.getSender())
                + " → " + WaybillUi.cityOf(waybill.getReceiver()));
        holder.timeView.setText(WaybillUi.formatTime(waybill.getCreatedAt()));
        holder.payView.setText(WaybillUi.payText(holder.itemView.getContext(),
                waybill.getPayStatus()));
        holder.amountView.setText(WaybillUi.money(waybill.getTotalAmount()));
        holder.itemView.setOnClickListener(v -> this.listener.onPickup(waybill));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView statusView;
        private final TextView senderView;
        private final TextView addressView;
        private final TextView routeView;
        private final TextView timeView;
        private final TextView payView;
        private final TextView amountView;

        Holder(View itemView) {
            super(itemView);
            this.statusView = itemView.findViewById(R.id.tv_pickup_status);
            this.senderView = itemView.findViewById(R.id.tv_pickup_sender);
            this.addressView = itemView.findViewById(R.id.tv_pickup_address);
            this.routeView = itemView.findViewById(R.id.tv_pickup_route);
            this.timeView = itemView.findViewById(R.id.tv_pickup_time);
            this.payView = itemView.findViewById(R.id.tv_pickup_pay);
            this.amountView = itemView.findViewById(R.id.tv_pickup_amount);
        }
    }
}
