package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 我的理赔列表。待审核理赔可直接撤销。
 */
public class ClaimListActivity extends AppCompatActivity {

    private LogisticsApi api;
    private LinearLayout container;
    private TextView countView;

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
        this.countView = this.findViewById(R.id.tv_claim_list_count);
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
            this.countView.setVisibility(View.GONE);
            this.container.addView(this.emptyView());
            return;
        }
        this.countView.setVisibility(View.VISIBLE);
        this.countView.setText(this.getString(R.string.claim_list_count, claims.size()));
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Claim claim : claims) {
            View row = inflater.inflate(R.layout.item_claim, this.container, false);
            this.bind(row, claim);
            this.container.addView(row);
        }
    }

    /** 绑定单张理赔卡片：类型、状态、金额、时间与操作。 */
    private void bind(View row, Claim claim) {
        TextView typeView = row.findViewById(R.id.tv_claim_type);
        typeView.setText(this.typeText(claim.getClaimType()));

        TextView statusView = row.findViewById(R.id.tv_claim_status);
        statusView.setText(this.statusText(claim.getStatus()));
        statusView.setTextColor(this.statusColor(claim.getStatus()));
        statusView.setBackgroundTintList(ColorStateList.valueOf(
                this.statusSoftColor(claim.getStatus())));

        TextView noView = row.findViewById(R.id.tv_claim_no);
        String source = this.sourceText(claim.getCoverageSource());
        noView.setText(source.isEmpty()
                ? claim.getClaimNo() : claim.getClaimNo() + " · " + source);

        TextView lossView = row.findViewById(R.id.tv_claim_loss);
        lossView.setText("¥" + amount(claim.getLossAmount()));

        TextView approvedView = row.findViewById(R.id.tv_claim_approved);
        if (claim.getApprovedAmount() != null) {
            approvedView.setText("¥" + amount(claim.getApprovedAmount()));
            approvedView.setTextSize(18);
            approvedView.setTextColor(ContextCompat.getColor(this,
                    claim.getStatus() == 2
                            ? R.color.fish_success_text : R.color.fish_text_primary));
        } else if (claim.getStatus() == 0) {
            approvedView.setText(R.string.claim_list_pending_amount);
            approvedView.setTextSize(14);
            approvedView.setTextColor(ContextCompat.getColor(this, R.color.fish_text_muted));
        } else {
            approvedView.setText(R.string.claim_value_empty);
            approvedView.setTextSize(18);
            approvedView.setTextColor(ContextCompat.getColor(this, R.color.fish_text_muted));
        }

        TextView waybillView = row.findViewById(R.id.tv_claim_waybill);
        waybillView.setText(this.getString(R.string.claim_list_waybill_format,
                claim.getWaybillNo()));

        TextView timeView = row.findViewById(R.id.tv_claim_time);
        timeView.setText(WaybillUi.formatTime(claim.getCreatedAt()));

        TextView cancelView = row.findViewById(R.id.tv_claim_cancel);
        if (claim.getStatus() == 0) {
            cancelView.setVisibility(View.VISIBLE);
            cancelView.setOnClickListener(v -> this.cancel(claim));
        } else {
            cancelView.setVisibility(View.GONE);
            cancelView.setOnClickListener(null);
        }

        row.setOnClickListener(v -> this.startActivity(
                ClaimDetailActivity.newIntent(this, claim.getClaimId())));
    }

    /** 空列表：给出申请入口提示，而不是只显示一行“暂无记录”。 */
    private View emptyView() {
        LinearLayout empty = new LinearLayout(this);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.setPadding(0, dp(56), 0, dp(56));
        empty.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText(R.string.claim_list_empty);
        title.setTextSize(15);
        title.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
        title.setGravity(Gravity.CENTER);
        title.getPaint().setFakeBoldText(true);
        empty.addView(title);

        TextView hint = new TextView(this);
        hint.setText(R.string.claim_list_empty_hint);
        hint.setTextSize(12);
        hint.setTextColor(ContextCompat.getColor(this, R.color.fish_text_muted));
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(dp(16), dp(8), dp(16), 0);
        empty.addView(hint);
        return empty;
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

    /** 状态标签的浅色底，与 statusColor 的深色文字配套。 */
    private int statusSoftColor(int status) {
        switch (status) {
            case 0:
                return ContextCompat.getColor(this, R.color.fish_warning_soft);
            case 1:
                return ContextCompat.getColor(this, R.color.fish_primary_soft);
            case 2:
                return ContextCompat.getColor(this, R.color.fish_success_soft);
            case 3:
                return ContextCompat.getColor(this, R.color.fish_error_soft);
            default:
                return ContextCompat.getColor(this, R.color.fish_divider);
        }
    }

    private String sourceText(int source) {
        if (source == 1) {
            return this.getString(R.string.claim_source_insurance);
        }
        if (source == 2) {
            return this.getString(R.string.claim_source_base);
        }
        return "";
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
