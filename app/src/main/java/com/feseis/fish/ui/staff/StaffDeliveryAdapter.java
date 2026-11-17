package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillAddress;
import com.feseis.fish.ui.orders.WaybillUi;

import java.util.ArrayList;
import java.util.List;

/**
 * 快递员派送列表：status=10 显示开始派送，status=4 显示签收与投递失败。
 */
public class StaffDeliveryAdapter extends RecyclerView.Adapter<StaffDeliveryAdapter.Holder> {

    public interface Listener {
        void onStart(Waybill waybill);

        void onSign(Waybill waybill);

        void onFail(Waybill waybill);
    }

    private final List<Waybill> items = new ArrayList<>();
    private final Listener listener;

    public StaffDeliveryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Waybill> waybills) {
        this.items.clear();
        if (waybills != null) {
            this.items.addAll(waybills);
        }
        this.notifyDataSetChanged();
    }

    public int size() {
        return this.items.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff_delivery, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Waybill waybill = this.items.get(position);
        holder.statusView.setText(waybill.getStatusName());
        holder.timeView.setText(WaybillUi.formatTime(waybill.getCreatedAt()));
        holder.waybillNoView.setText(waybill.getWaybillNo());
        WaybillAddress receiver = waybill.getReceiver();
        if (receiver != null) {
            holder.receiverView.setText(receiver.getName() + "  " + receiver.getPhone());
            holder.addressView.setText(receiver.fullAddress());
        }
        holder.itemNameView.setText(waybill.getItemName() + "  " + waybill.getItemWeight() + " kg");

        boolean inbound = waybill.getStatus() == 10;
        holder.startButton.setVisibility(inbound ? View.VISIBLE : View.GONE);
        holder.signButton.setVisibility(inbound ? View.GONE : View.VISIBLE);
        holder.failButton.setVisibility(inbound ? View.GONE : View.VISIBLE);
        holder.startButton.setOnClickListener(v -> this.listener.onStart(waybill));
        holder.signButton.setOnClickListener(v -> this.listener.onSign(waybill));
        holder.failButton.setOnClickListener(v -> this.listener.onFail(waybill));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView statusView;
        private final TextView timeView;
        private final TextView waybillNoView;
        private final TextView receiverView;
        private final TextView addressView;
        private final TextView itemNameView;
        private final View startButton;
        private final View signButton;
        private final View failButton;

        Holder(View itemView) {
            super(itemView);
            this.statusView = itemView.findViewById(R.id.tv_delivery_status);
            this.timeView = itemView.findViewById(R.id.tv_delivery_time);
            this.waybillNoView = itemView.findViewById(R.id.tv_delivery_waybill_no);
            this.receiverView = itemView.findViewById(R.id.tv_delivery_receiver);
            this.addressView = itemView.findViewById(R.id.tv_delivery_address);
            this.itemNameView = itemView.findViewById(R.id.tv_delivery_item);
            this.startButton = itemView.findViewById(R.id.btn_delivery_start);
            this.signButton = itemView.findViewById(R.id.btn_delivery_sign);
            this.failButton = itemView.findViewById(R.id.btn_delivery_fail);
        }
    }
}
