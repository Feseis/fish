package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.HandoverItem;
import com.feseis.fish.logistics.model.StaffHandover;

/**
 * 交接单详细清单：只读，展示每票运单与装车状态。
 */
public class StaffHandoverManifestActivity extends AppCompatActivity {

    private static final String EXTRA_HANDOVER_ID = "extra_handover_id";

    private LogisticsApi api;
    private String handoverId;
    private TextView progressView;
    private LinearLayout itemsContainer;

    public static Intent newIntent(Context context, String handoverId) {
        Intent intent = new Intent(context, StaffHandoverManifestActivity.class);
        intent.putExtra(EXTRA_HANDOVER_ID, handoverId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_staff_handover_manifest);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.staff_handover_manifest_root), (v, insets) -> {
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
        this.progressView = this.findViewById(R.id.tv_manifest_progress);
        this.itemsContainer = this.findViewById(R.id.ll_manifest_items);
        this.findViewById(R.id.tv_manifest_back).setOnClickListener(v -> this.finish());
        if (this.handoverId == null || this.handoverId.isEmpty()) {
            this.finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.load();
    }

    private void load() {
        if (this.handoverId == null || this.handoverId.isEmpty()) {
            return;
        }
        this.api.getStaffHandover(this.handoverId, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null) {
                Toast.makeText(this,
                        getString(R.string.staff_handover_load_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            this.render(result.getData());
        });
    }

    private void render(StaffHandover handover) {
        this.progressView.setText(this.getString(R.string.staff_handover_manifest_progress,
                handover.getLoadedItems(), handover.getTotalItems()));
        this.itemsContainer.removeAllViews();
        if (handover.getItems().isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.staff_handover_manifest_empty);
            empty.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
            empty.setTextSize(13);
            this.itemsContainer.addView(empty);
            return;
        }
        for (HandoverItem item : handover.getItems()) {
            View row = this.getLayoutInflater()
                    .inflate(R.layout.item_handover_waybill, this.itemsContainer, false);
            TextView noView = row.findViewById(R.id.tv_handover_item_no);
            TextView stateView = row.findViewById(R.id.tv_handover_item_state);
            noView.setText(item.getWaybillNo());
            stateView.setText(item.isLoaded()
                    ? R.string.staff_handover_loaded : R.string.staff_handover_pending);
            stateView.setTextColor(ContextCompat.getColor(this, item.isLoaded()
                    ? R.color.fish_primary : R.color.fish_text_secondary));
            this.itemsContainer.addView(row);
        }
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
