package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.HandoverItem;
import com.feseis.fish.logistics.model.StaffHandover;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * 司机交接单详情：查看清单、逐票装车、发车、到达。
 */
public class StaffHandoverDetailActivity extends AppCompatActivity {

    private static final String EXTRA_HANDOVER_ID = "extra_handover_id";

    private LogisticsApi api;
    private String handoverId;
    private StaffHandover handover;
    private boolean loading;
    private boolean loadingAll;
    private final List<String> loadAllFailures = new ArrayList<>();

    private TextView noView;
    private TextView statusView;
    private TextView routeView;
    private TextView lineView;
    private TextView vehicleView;
    private TextView driverView;
    private TextView progressView;
    private View loadCard;
    private TextInputEditText waybillInput;
    private MaterialButton loadButton;
    private MaterialButton loadAllButton;
    private MaterialButton manifestButton;
    private MaterialButton departButton;
    private MaterialButton arriveButton;

    public static Intent newIntent(Context context, String handoverId) {
        Intent intent = new Intent(context, StaffHandoverDetailActivity.class);
        intent.putExtra(EXTRA_HANDOVER_ID, handoverId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_staff_handover_detail);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.staff_handover_detail_root), (v, insets) -> {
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
        this.api = LogisticsApiProvider.get(this);
        this.handoverId = this.getIntent().getStringExtra(EXTRA_HANDOVER_ID);
        this.bindViews();
        if (this.handoverId == null || this.handoverId.isEmpty()) {
            Toast.makeText(this,
                    this.getString(R.string.staff_handover_load_failed, ""),
                    Toast.LENGTH_LONG).show();
            this.finish();
        }
    }

    private void bindViews() {
        this.findViewById(R.id.tv_handover_detail_back).setOnClickListener(v -> this.finish());
        this.noView = this.findViewById(R.id.tv_handover_detail_no);
        this.statusView = this.findViewById(R.id.tv_handover_detail_status);
        this.routeView = this.findViewById(R.id.tv_handover_detail_route);
        this.lineView = this.findViewById(R.id.tv_handover_detail_line);
        this.vehicleView = this.findViewById(R.id.tv_handover_detail_vehicle);
        this.driverView = this.findViewById(R.id.tv_handover_detail_driver);
        this.progressView = this.findViewById(R.id.tv_handover_detail_progress);
        this.loadCard = this.findViewById(R.id.card_handover_load);
        this.waybillInput = this.findViewById(R.id.et_handover_waybill);
        this.loadButton = this.findViewById(R.id.btn_handover_load);
        this.loadAllButton = this.findViewById(R.id.btn_handover_load_all);
        this.manifestButton = this.findViewById(R.id.btn_handover_manifest);
        this.departButton = this.findViewById(R.id.btn_handover_depart);
        this.arriveButton = this.findViewById(R.id.btn_handover_arrive);

        this.loadButton.setOnClickListener(v -> this.loadOne());
        this.loadAllButton.setOnClickListener(v -> this.confirmLoadAll());
        this.manifestButton.setOnClickListener(v -> this.startActivity(
                StaffHandoverManifestActivity.newIntent(this, this.handoverId)));
        this.departButton.setOnClickListener(v -> this.confirmDepart());
        this.arriveButton.setOnClickListener(v -> this.confirmArrive());
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.load();
    }

    private void load() {
        if (this.loading) {
            return;
        }
        this.loading = true;
        this.api.getStaffHandover(this.handoverId, result -> {
            this.loading = false;
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.staff_handover_load_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                this.finish();
                return;
            }
            this.handover = result.getData();
            this.render();
        });
    }

    private void render() {
        this.noView.setText(this.handover.getHandoverNo());
        this.statusView.setText(this.handover.getStatusName());
        this.routeView.setText(this.handover.getFromSiteName()
                + " → " + this.handover.getToSiteName());
        this.lineView.setText(this.handover.getLineCode());
        String plate = this.handover.getVehiclePlate();
        this.vehicleView.setText(this.getString(R.string.staff_handover_vehicle_format,
                plate == null || plate.isEmpty()
                        ? this.getString(R.string.staff_handover_vehicle_unset) : plate));
        this.driverView.setText(this.getString(R.string.staff_handover_driver_format,
                this.handover.getDriverName() == null ? "" : this.handover.getDriverName()));
        this.progressView.setText(this.getString(R.string.staff_handover_progress,
                this.handover.getLoadedItems(), this.handover.getTotalItems()));

        boolean pending = this.handover.getStatus() == 0;
        this.loadCard.setVisibility(pending ? View.VISIBLE : View.GONE);
        boolean editable = pending && !this.loadingAll;
        this.waybillInput.setEnabled(editable);
        this.loadButton.setEnabled(editable);
        this.departButton.setEnabled(!this.loadingAll);
        this.arriveButton.setEnabled(!this.loadingAll);
        int unloaded = Math.max(0, this.handover.getTotalItems() - this.handover.getLoadedItems());
        if (this.loadingAll) {
            this.loadAllButton.setVisibility(View.VISIBLE);
            this.loadAllButton.setEnabled(false);
        } else {
            boolean canLoadAll = pending && unloaded > 0;
            this.loadAllButton.setVisibility(canLoadAll ? View.VISIBLE : View.GONE);
            this.loadAllButton.setEnabled(canLoadAll);
            if (canLoadAll) {
                this.loadAllButton.setText(this.getString(
                        R.string.staff_handover_load_all_format, unloaded));
            }
        }
        boolean allLoaded = this.handover.getTotalItems() > 0
                && this.handover.getLoadedItems() >= this.handover.getTotalItems();
        this.departButton.setVisibility(pending && allLoaded ? View.VISIBLE : View.GONE);
        this.arriveButton.setVisibility(this.handover.getStatus() == 1 ? View.VISIBLE : View.GONE);
    }

    private void loadOne() {
        if (this.loadingAll) {
            return;
        }
        String waybillNo = this.waybillInput.getText() == null
                ? "" : this.waybillInput.getText().toString().trim();
        if (waybillNo.isEmpty()) {
            Toast.makeText(this, R.string.staff_handover_waybill_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        this.loadButton.setEnabled(false);
        this.api.loadHandover(this.handoverId, waybillNo, result -> {
            this.loadButton.setEnabled(true);
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.staff_handover_load_failed_action,
                                describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.staff_handover_load_success,
                    Toast.LENGTH_SHORT).show();
            this.waybillInput.setText("");
            this.load();
        });
    }

    private void confirmLoadAll() {
        if (this.loadingAll || this.handover == null) {
            return;
        }
        List<HandoverItem> items = this.pendingItems();
        if (items.isEmpty()) {
            Toast.makeText(this, R.string.staff_handover_load_all_none, Toast.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setMessage(this.getString(R.string.staff_handover_load_all_confirm, items.size()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_handover_load_all_action,
                        (dialog, which) -> this.loadAll(items))
                .show();
    }

    private List<HandoverItem> pendingItems() {
        List<HandoverItem> items = new ArrayList<>();
        if (this.handover == null) {
            return items;
        }
        for (HandoverItem item : this.handover.getItems()) {
            if (!item.isLoaded()) {
                items.add(item);
            }
        }
        return items;
    }

    private void loadAll(List<HandoverItem> items) {
        this.loadingAll = true;
        this.loadAllFailures.clear();
        this.waybillInput.setEnabled(false);
        this.loadButton.setEnabled(false);
        this.loadAllButton.setEnabled(false);
        this.departButton.setEnabled(false);
        this.arriveButton.setEnabled(false);
        this.loadNext(items, 0);
    }

    private void loadNext(List<HandoverItem> items, int index) {
        if (this.isFinishing() || this.isDestroyed()) {
            return;
        }
        if (index >= items.size()) {
            this.finishLoadAll(items.size());
            return;
        }
        HandoverItem item = items.get(index);
        this.loadAllButton.setText(this.getString(R.string.staff_handover_load_all_progress,
                index + 1, items.size()));
        this.api.loadHandover(this.handoverId, item.getWaybillNo(), result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess()) {
                this.loadAllFailures.add(item.getWaybillNo() + "：" + describe(result.getError()));
            }
            this.loadNext(items, index + 1);
        });
    }

    private void finishLoadAll(int total) {
        this.loadingAll = false;
        int success = total - this.loadAllFailures.size();
        this.load();
        if (this.loadAllFailures.isEmpty()) {
            Toast.makeText(this, this.getString(R.string.staff_handover_load_all_success, success),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.staff_handover_load_all_partial_title)
                .setMessage(this.getString(R.string.staff_handover_load_all_partial_message,
                        success, this.loadAllFailures.size(), this.formatFailures()))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String formatFailures() {
        StringBuilder builder = new StringBuilder();
        for (String failure : this.loadAllFailures) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(failure);
        }
        return builder.toString();
    }

    private void confirmDepart() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.staff_handover_depart_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_handover_depart,
                        (dialog, which) -> this.depart())
                .show();
    }

    private void depart() {
        this.departButton.setEnabled(false);
        this.api.departHandover(this.handoverId, result -> {
            this.departButton.setEnabled(true);
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.staff_handover_depart_failed,
                                describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.staff_handover_depart_success,
                    Toast.LENGTH_SHORT).show();
            this.load();
        });
    }

    private void confirmArrive() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.staff_handover_arrive_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_handover_arrive,
                        (dialog, which) -> this.arrive())
                .show();
    }

    private void arrive() {
        this.arriveButton.setEnabled(false);
        this.api.arriveHandover(this.handoverId, result -> {
            this.arriveButton.setEnabled(true);
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.staff_handover_arrive_failed,
                                describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.staff_handover_arrive_success,
                    Toast.LENGTH_SHORT).show();
            this.load();
        });
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
