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
import java.util.Locale;

/**
 * 待揽收/退回签收列表适配器。展示运单号与上门地址；点击卡片进入核验。
 * 支持本地关键字过滤，只过滤已加载数据。
 */
public class StaffPickupAdapter extends RecyclerView.Adapter<StaffPickupAdapter.Holder> {

    public interface Listener {
        void onPickup(Waybill waybill);
    }

    private final List<Waybill> allItems = new ArrayList<>();
    private final List<Waybill> items = new ArrayList<>();
    private final Listener listener;
    private String query = "";

    public StaffPickupAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Waybill> waybills) {
        this.allItems.clear();
        if (waybills != null) {
            this.allItems.addAll(waybills);
        }
        this.applyFilter();
    }

    public void append(List<Waybill> waybills) {
        if (waybills == null || waybills.isEmpty()) {
            return;
        }
        this.allItems.addAll(waybills);
        this.applyFilter();
    }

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
            for (Waybill waybill : this.allItems) {
                if (matches(waybill, keyword)) {
                    this.items.add(waybill);
                }
            }
        }
        this.notifyDataSetChanged();
    }

    private static boolean matches(Waybill waybill, String keyword) {
        return contains(waybill.getWaybillNo(), keyword)
                || contains(waybill.getItemName(), keyword)
                || contains(waybill.getSender(), keyword)
                || contains(waybill.getReceiver(), keyword);
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.CHINA).contains(keyword);
    }

    private static boolean contains(com.feseis.fish.logistics.model.WaybillAddress address,
                                    String keyword) {
        return address != null
                && (contains(address.getName(), keyword) || contains(address.getPhone(), keyword));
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
        holder.waybillView.setText(holder.itemView.getContext().getString(
                R.string.staff_pickup_waybill_no, waybill.getWaybillNo()));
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
        private final TextView waybillView;
        private final TextView senderView;
        private final TextView addressView;
        private final TextView routeView;
        private final TextView timeView;
        private final TextView payView;
        private final TextView amountView;

        Holder(View itemView) {
            super(itemView);
            this.statusView = itemView.findViewById(R.id.tv_pickup_status);
            this.waybillView = itemView.findViewById(R.id.tv_pickup_waybill);
            this.senderView = itemView.findViewById(R.id.tv_pickup_sender);
            this.addressView = itemView.findViewById(R.id.tv_pickup_address);
            this.routeView = itemView.findViewById(R.id.tv_pickup_route);
            this.timeView = itemView.findViewById(R.id.tv_pickup_time);
            this.payView = itemView.findViewById(R.id.tv_pickup_pay);
            this.amountView = itemView.findViewById(R.id.tv_pickup_amount);
        }
    }
}
