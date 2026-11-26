package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.logistics.model.StaffHandover;

import java.util.ArrayList;
import java.util.List;

/**
 * 司机交接单列表。
 */
public class StaffHandoverAdapter extends RecyclerView.Adapter<StaffHandoverAdapter.Holder> {

    public interface OnClickListener {
        void onClick(StaffHandover handover);
    }

    private final List<StaffHandover> items = new ArrayList<>();
    private final OnClickListener listener;

    public StaffHandoverAdapter(OnClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<StaffHandover> handovers) {
        this.items.clear();
        if (handovers != null) {
            this.items.addAll(handovers);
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
                .inflate(R.layout.item_staff_handover, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        StaffHandover handover = this.items.get(position);
        holder.noView.setText(handover.getHandoverNo());
        holder.statusView.setText(handover.getDirection() == 2
                ? holder.itemView.getContext().getString(
                        R.string.staff_handover_return_status, handover.getStatusName())
                : handover.getStatusName());
        holder.routeView.setText(handover.getFromSiteName() + " → " + handover.getToSiteName());
        holder.lineView.setText(handover.getLineCode());
        String plate = handover.getVehiclePlate();
        holder.vehicleView.setText(plate == null || plate.isEmpty()
                ? holder.itemView.getContext().getString(R.string.staff_handover_vehicle_unset)
                : plate);
        holder.progressView.setText(holder.itemView.getContext().getString(
                R.string.staff_handover_progress,
                handover.getLoadedItems(), handover.getTotalItems()));
        holder.itemView.setOnClickListener(v -> this.listener.onClick(handover));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView noView;
        private final TextView statusView;
        private final TextView routeView;
        private final TextView lineView;
        private final TextView vehicleView;
        private final TextView progressView;

        Holder(View itemView) {
            super(itemView);
            this.noView = itemView.findViewById(R.id.tv_handover_no);
            this.statusView = itemView.findViewById(R.id.tv_handover_status);
            this.routeView = itemView.findViewById(R.id.tv_handover_route);
            this.lineView = itemView.findViewById(R.id.tv_handover_line);
            this.vehicleView = itemView.findViewById(R.id.tv_handover_vehicle);
            this.progressView = itemView.findViewById(R.id.tv_handover_progress);
        }
    }
}
