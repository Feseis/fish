package com.feseis.fish.ui.orders;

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
import com.feseis.fish.logistics.model.Claim;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.ui.auth.LoginGate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;

/**
 * 理赔详情：展示申请与审核信息，支持查看运单、撤销与重新申请。
 */
public class ClaimDetailActivity extends AppCompatActivity {

    private static final String EXTRA_CLAIM_ID = "extra_claim_id";

    private LogisticsApi api;
    private String claimId;
    private Claim claim;
    private boolean loading;
    private boolean cancelling;

    private TextView noView;
    private TextView statusView;
    private LinearLayout fieldsContainer;
    private MaterialButton cancelButton;
    private MaterialButton reapplyButton;

    public static Intent newIntent(Context context, String claimId) {
        Intent intent = new Intent(context, ClaimDetailActivity.class);
        intent.putExtra(EXTRA_CLAIM_ID, claimId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_claim_detail);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.claim_detail_root),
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
        this.claimId = this.getIntent().getStringExtra(EXTRA_CLAIM_ID);
        this.bindViews();
        if (this.claimId == null || this.claimId.isEmpty()) {
            this.finish();
        }
    }

    private void bindViews() {
        this.findViewById(R.id.tv_claim_detail_back).setOnClickListener(v -> this.finish());
        this.noView = this.findViewById(R.id.tv_claim_detail_no);
        this.statusView = this.findViewById(R.id.tv_claim_detail_status);
        this.fieldsContainer = this.findViewById(R.id.ll_claim_detail_fields);
        this.findViewById(R.id.btn_claim_detail_waybill)
                .setOnClickListener(v -> this.openWaybill());
        this.cancelButton = this.findViewById(R.id.btn_claim_detail_cancel);
        this.reapplyButton = this.findViewById(R.id.btn_claim_detail_reapply);
        this.cancelButton.setOnClickListener(v -> this.confirmCancel());
        this.reapplyButton.setOnClickListener(v -> this.reapply());
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.load();
    }

    private void load() {
        if (this.loading || this.claimId == null || this.claimId.isEmpty()) {
            return;
        }
        this.loading = true;
        this.api.getClaim(this.claimId, result -> {
            this.loading = false;
            if (!result.isSuccess() || result.getData() == null) {
                Toast.makeText(this,
                        this.getString(R.string.claim_detail_load_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                this.finish();
                return;
            }
            this.claim = result.getData();
            this.render();
        });
    }

    private void render() {
        if (this.claim == null) {
            return;
        }
        this.noView.setText(this.claim.getClaimNo());
        this.statusView.setText(this.statusText(this.claim.getStatus()));
        this.statusView.setTextColor(this.statusColor(this.claim.getStatus()));

        this.fieldsContainer.removeAllViews();
        this.addField(R.string.waybill_detail_waybill_no, dash(this.claim.getWaybillNo()));
        this.addField(R.string.claim_detail_label_applicant, dash(this.claim.getApplicantName()));
        this.addField(R.string.claim_detail_label_apply_source, this.applySourceText(this.claim.getSource()));
        this.addField(R.string.claim_detail_label_type, this.typeText(this.claim.getClaimType()));
        this.addField(R.string.claim_detail_label_loss, WaybillUi.money(this.claim.getLossAmount()));
        this.addField(R.string.claim_detail_label_coverage, this.moneyOrDash(this.claim.getCoverageAmount()));
        this.addField(R.string.claim_detail_label_coverage_source,
                this.coverageSourceText(this.claim.getCoverageSource()));
        this.addField(R.string.claim_detail_label_approved, this.moneyOrDash(this.claim.getApprovedAmount()));
        this.addField(R.string.claim_detail_label_payout_no, dash(this.claim.getPayoutNo()));
        this.addField(R.string.claim_detail_label_created,
                dash(WaybillUi.formatTime(this.claim.getCreatedAt())));
        this.addField(R.string.claim_detail_label_audited,
                dash(WaybillUi.formatTime(this.claim.getAuditedAt())));
        this.addField(R.string.claim_detail_label_audit_operator,
                dash(this.claim.getAuditOperatorName()));
        this.addField(R.string.claim_detail_label_paid,
                dash(WaybillUi.formatTime(this.claim.getPaidAt())));
        this.addField(R.string.claim_detail_label_audit_remark, dash(this.claim.getAuditRemark()));
        this.addField(R.string.claim_detail_label_reason, dash(this.claim.getClaimReason()));

        this.cancelButton.setVisibility(this.claim.getStatus() == 0 ? View.VISIBLE : View.GONE);
        boolean canReapply = this.claim.getStatus() == 3 || this.claim.getStatus() == 4;
        this.reapplyButton.setVisibility(canReapply ? View.VISIBLE : View.GONE);
    }

    private void openWaybill() {
        if (this.claim == null || this.claim.getWaybillId() == null
                || this.claim.getWaybillId().isEmpty()) {
            return;
        }
        this.startActivity(WaybillDetailActivity.newIntent(this, this.claim.getWaybillId()));
    }

    private void confirmCancel() {
        if (this.claim == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.claim_detail_cancel_confirm)
                .setNegativeButton(R.string.address_cancel, null)
                .setPositiveButton(R.string.claim_detail_cancel_action, (dialog, which) ->
                        this.cancel())
                .show();
    }

    private void cancel() {
        if (this.cancelling) {
            return;
        }
        this.cancelling = true;
        this.cancelButton.setEnabled(false);
        this.api.cancelClaim(this.claimId, result -> {
            this.cancelling = false;
            this.cancelButton.setEnabled(true);
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        this.getString(R.string.claim_cancel_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.claim_cancel_performed, Toast.LENGTH_SHORT).show();
            if (result.getData() != null) {
                this.claim = result.getData();
                this.render();
            } else {
                this.load();
            }
        });
    }

    private void reapply() {
        if (this.claim == null || this.reapplyButton == null) {
            return;
        }
        this.reapplyButton.setEnabled(false);
        this.api.getWaybill(this.claim.getWaybillId(), result -> {
            this.reapplyButton.setEnabled(true);
            if (!result.isSuccess() || result.getData() == null) {
                String message = result.getError() == null
                        ? "" : result.getError().getMessage();
                Toast.makeText(this,
                        this.getString(R.string.claim_reapply_load_failed, message),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Waybill waybill = result.getData();
            if (!waybill.isClaimable()) {
                Toast.makeText(this, R.string.claim_reapply_not_eligible,
                        Toast.LENGTH_LONG).show();
                return;
            }
            this.startActivity(ClaimApplyActivity.newIntent(this, waybill.getWaybillId(),
                    waybill.getClaimCoverageSource() == 2, waybill.getWaybillNo(),
                    waybill.getClaimCoverageLimit()));
        });
    }

    private void addField(int labelRes, String value) {
        TextView label = new TextView(this);
        label.setText(labelRes);
        label.setTextSize(12);
        label.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = this.dp(8);
        this.fieldsContainer.addView(label, labelParams);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextSize(14);
        valueView.setTextColor(ContextCompat.getColor(this, R.color.fish_text_primary));
        this.fieldsContainer.addView(valueView);
    }

    private int statusColor(int status) {
        switch (status) {
            case 0:
                return ContextCompat.getColor(this, R.color.fish_warning_text);
            case 1:
                return ContextCompat.getColor(this, R.color.fish_primary);
            case 2:
                return ContextCompat.getColor(this, R.color.fish_success_text);
            case 3:
                return ContextCompat.getColor(this, R.color.fish_error_text);
            default:
                return ContextCompat.getColor(this, R.color.fish_text_secondary);
        }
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
                return this.getString(R.string.claim_source_unknown);
        }
    }

    private String applySourceText(int source) {
        switch (source) {
            case 1:
                return this.getString(R.string.claim_apply_source_app);
            case 2:
                return this.getString(R.string.claim_apply_source_admin);
            default:
                return this.getString(R.string.claim_source_unknown);
        }
    }

    private String coverageSourceText(int coverageSource) {
        switch (coverageSource) {
            case 1:
                return this.getString(R.string.claim_source_insurance);
            case 2:
                return this.getString(R.string.claim_source_base);
            default:
                return this.getString(R.string.claim_source_unknown);
        }
    }

    private String typeText(int claimType) {
        switch (claimType) {
            case 1:
                return this.getString(R.string.claim_type_lost);
            case 2:
                return this.getString(R.string.claim_type_broken);
            case 3:
                return this.getString(R.string.claim_type_short);
            default:
                return this.getString(R.string.claim_type_unknown);
        }
    }

    private String moneyOrDash(BigDecimal amount) {
        return amount == null ? this.getString(R.string.claim_value_empty)
                : WaybillUi.money(amount);
    }

    private String dash(String value) {
        return value == null || value.isEmpty() ? this.getString(R.string.claim_value_empty) : value;
    }

    private int dp(int value) {
        return Math.round(value * this.getResources().getDisplayMetrics().density);
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
