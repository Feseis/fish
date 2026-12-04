package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.os.Bundle;
import android.view.Gravity;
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
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.Claim;
import com.feseis.fish.ui.auth.LoginGate;
import com.google.android.material.button.MaterialButton;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 我的理赔列表。待审核理赔可直接撤销。
 */
public class ClaimListActivity extends AppCompatActivity {

    private LogisticsApi api;
    private LinearLayout container;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_claim_list);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.claim_list_root),
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    int pad = Math.round(20 * this.getResources().getDisplayMetrics().density);
                    v.setPadding(bars.left + pad, bars.top + pad,
                            bars.right + pad, bars.bottom + pad);
                    return insets;
                });

        if (!SessionStore.get().isLoggedIn()) {
            LoginGate.start(this);
            this.finish();
            return;
        }
        this.api = LogisticsApiProvider.get(this);
        this.container = this.findViewById(R.id.ll_claim_list);
        this.findViewById(R.id.tv_claim_list_back).setOnClickListener(v -> this.finish());
        this.load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.api != null) {
            this.load();
        }
    }

    private void load() {
        this.api.listClaims(1, 100, result -> {
            if (!result.isSuccess() || result.getData() == null) {
                Toast.makeText(this, R.string.claim_list_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            this.render(result.getData());
        });
    }

    private void render(List<Claim> claims) {
        this.container.removeAllViews();
        if (claims.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.claim_list_empty);
            empty.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
            empty.setPadding(0, dp(16), 0, dp(16));
            this.container.addView(empty);
            return;
        }
        for (Claim claim : claims) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(10);
            row.setLayoutParams(params);

            TextView text = new TextView(this);
            text.setText(this.getString(R.string.claim_list_item,
                    claim.getClaimNo(), this.statusText(claim.getStatus()),
                    claim.getWaybillNo(),
                    amount(claim.getLossAmount()),
                    amount(claim.getApprovedAmount())));
            text.setTextSize(13);
            text.setTextColor(ContextCompat.getColor(this, R.color.fish_text_primary));
            text.setLineSpacing(dp(4), 1f);
            row.addView(text);

            String remark = claim.getAuditRemark();
            if (remark != null && !remark.isEmpty()) {
                TextView remarkView = new TextView(this);
                remarkView.setText(remark);
                remarkView.setTextSize(12);
                remarkView.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
                remarkView.setPadding(0, dp(6), 0, 0);
                row.addView(remarkView);
            }

            if (claim.getStatus() == 0) {
                MaterialButton cancel = new MaterialButton(this, null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle);
                cancel.setText(R.string.claim_cancel);
                cancel.setTextSize(13);
                cancel.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                cancel.setOnClickListener(v -> this.cancel(claim));
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                btnParams.topMargin = dp(6);
                row.addView(cancel, btnParams);
            }
            this.container.addView(row);
        }
    }

    private void cancel(Claim claim) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setMessage(R.string.claim_cancel)
                .setNegativeButton(R.string.address_cancel, null)
                .setPositiveButton(R.string.claim_cancel, (dialog, which) ->
                        this.api.cancelClaim(claim.getClaimId(), result -> {
                            if (!result.isSuccess()) {
                                String message = result.getError() == null
                                        ? "" : result.getError().getMessage();
                                Toast.makeText(this,
                                        this.getString(R.string.claim_cancel_failed, message),
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            Toast.makeText(this, R.string.claim_cancel_performed,
                                    Toast.LENGTH_SHORT).show();
                            this.load();
                        }))
                .show();
    }

    private String statusText(int status) {
        switch (status) {
            case 0:
                return this.getString(R.string.claim_status_pending);
            case 1:
                return this.getString(R.string.claim_status_wait_payout);
            case 2:
                return this.getString(R.string.claim_status_paid);
            case 3:
                return this.getString(R.string.claim_status_rejected);
            case 4:
                return this.getString(R.string.claim_status_cancelled);
            default:
                return "—";
        }
    }

    private int dp(int value) {
        return Math.round(value * this.getResources().getDisplayMetrics().density);
    }

    private static String amount(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value)
                .setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
