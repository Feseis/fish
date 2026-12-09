package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import com.feseis.fish.logistics.model.CancelReason;
import com.feseis.fish.logistics.model.Claim;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillAddress;
import com.feseis.fish.logistics.model.WaybillCancelResult;
import com.feseis.fish.logistics.model.WaybillTrace;
import com.feseis.fish.ui.payment.PaymentActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * 运单详情：状态、寄收、物品、金额、轨迹，支持继续支付与取消。
 */
public class WaybillDetailActivity extends AppCompatActivity {

    private static final String EXTRA_WAYBILL_ID = "extra_waybill_id";

    private static final int STATUS_PENDING_PICKUP = 1;
    private static final int STATUS_PICKED = 2;
    private static final int STATUS_IN_TRANSIT = 3;
    private static final int STATUS_INBOUND = 10;

    private LogisticsApi api;
    private String waybillId;
    private Waybill waybill;
    private boolean loading;

    private TextView noView;
    private TextView statusView;
    private TextView payView;
    private View pickupCodeRow;
    private TextView pickupCodeView;
    private View receiverCodeRow;
    private TextView receiverCodeView;
    private TextView receiverCodeHint;
    private TextView senderView;
    private TextView senderContactView;
    private TextView receiverView;
    private TextView receiverContactView;
    private TextView itemView;
    private TextView weightView;
    private TextView declaredView;
    private TextView remarkView;
    private TextView freightView;
    private TextView insuredView;
    private TextView totalView;
    private View claimRow;
    private TextView claimView;
    private MaterialButton claimButton;
    private Claim latestClaim;
    private LinearLayout traceContainer;
    private MaterialButton payButton;
    private MaterialButton cancelButton;
    private ActivityResultLauncher<Intent> paymentLauncher;
    private boolean paidJustNow;

    public static Intent newIntent(Context context, String waybillId) {
        Intent intent = new Intent(context, WaybillDetailActivity.class);
        intent.putExtra(EXTRA_WAYBILL_ID, waybillId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_waybill_detail);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.waybill_detail_root), (v, insets) -> {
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
        this.waybillId = this.getIntent().getStringExtra(EXTRA_WAYBILL_ID);
        this.paymentLauncher = this.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        this.paidJustNow = true;
                        if (this.waybill != null) {
                            this.render();
                        }
                        this.load();
                    }
                });
        this.bindViews();

        if (this.waybillId == null || this.waybillId.isEmpty()) {
            Toast.makeText(this, this.getString(R.string.waybill_detail_load_failed, ""),
                    Toast.LENGTH_LONG).show();
            this.finish();
        }
    }

    private void bindViews() {
        this.findViewById(R.id.tv_detail_back).setOnClickListener(v -> this.finish());
        this.noView = this.findViewById(R.id.tv_detail_no);
        this.statusView = this.findViewById(R.id.tv_detail_status);
        this.payView = this.findViewById(R.id.tv_detail_pay);
        this.pickupCodeRow = this.findViewById(R.id.row_detail_pickup_code);
        this.pickupCodeView = this.findViewById(R.id.tv_detail_pickup_code);
        this.receiverCodeRow = this.findViewById(R.id.row_detail_receiver_code);
        this.receiverCodeView = this.findViewById(R.id.tv_detail_receiver_code);
        this.receiverCodeHint = this.findViewById(R.id.tv_detail_receiver_code_hint);
        this.senderView = this.findViewById(R.id.tv_detail_sender);
        this.senderContactView = this.findViewById(R.id.tv_detail_sender_contact);
        this.receiverView = this.findViewById(R.id.tv_detail_receiver);
        this.receiverContactView = this.findViewById(R.id.tv_detail_receiver_contact);
        this.itemView = this.findViewById(R.id.tv_detail_item);
        this.weightView = this.findViewById(R.id.tv_detail_weight);
        this.declaredView = this.findViewById(R.id.tv_detail_declared);
        this.remarkView = this.findViewById(R.id.tv_detail_remark);
        this.freightView = this.findViewById(R.id.tv_detail_freight);
        this.insuredView = this.findViewById(R.id.tv_detail_insured);
        this.totalView = this.findViewById(R.id.tv_detail_total);
        this.claimRow = this.findViewById(R.id.row_detail_claim);
        this.claimView = this.findViewById(R.id.tv_detail_claim);
        this.claimButton = this.findViewById(R.id.btn_detail_claim);
        this.claimButton.setOnClickListener(v -> {
            if (this.waybill == null) {
                return;
            }
            this.startActivity(ClaimApplyActivity.newIntent(this, this.waybillId,
                    this.isBaseLiability(), this.waybill.getWaybillNo(),
                    this.waybill.getClaimCoverageLimit()));
        });
        this.claimRow.setOnClickListener(v -> {
            if (this.latestClaim != null) {
                this.startActivity(ClaimDetailActivity.newIntent(this,
                        this.latestClaim.getClaimId()));
            }
        });
        this.traceContainer = this.findViewById(R.id.ll_detail_traces);
        this.payButton = this.findViewById(R.id.btn_detail_pay);
        this.cancelButton = this.findViewById(R.id.btn_detail_cancel);

        this.payButton.setOnClickListener(v -> {
            if (this.paidJustNow) {
                this.finish();
            } else {
                this.openPayment();
            }
        });
        this.cancelButton.setOnClickListener(v -> this.showCancelDialog());
        this.noView.setOnClickListener(v -> this.copyToClipboard(
                this.getString(R.string.waybill_detail_waybill_no),
                this.waybill == null ? "" : this.waybill.getWaybillNo()));
        this.pickupCodeView.setOnClickListener(v -> this.copyToClipboard(
                this.getString(R.string.waybill_detail_pickup_code),
                this.waybill == null ? "" : this.waybill.getPickupCode()));
        this.receiverCodeView.setOnClickListener(v -> this.copyToClipboard(
                this.getString(R.string.waybill_detail_receiver_code),
                this.waybill == null ? "" : this.waybill.getReceiverCode()));
    }

    private void copyToClipboard(String label, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        ClipboardManager manager = (ClipboardManager) this.getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager == null) {
            return;
        }
        manager.setPrimaryClip(ClipData.newPlainText(label, text));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, R.string.waybill_detail_copy_success, Toast.LENGTH_SHORT).show();
        }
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
        this.api.getWaybill(this.waybillId, result -> {
            this.loading = false;
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.waybill_detail_load_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                this.finish();
                return;
            }
            this.waybill = result.getData();
            this.render();
            this.loadClaim();
        });
        this.api.listTraces(this.waybillId, result -> {
            if (result.isSuccess()) {
                this.renderTraces(result.getData());
            }
        });
    }

    private void render() {
        this.noView.setText(this.waybill.getWaybillNo());
        String statusName = this.waybill.getStatusName();
        if (this.waybill.isCancelPending()) {
            statusName = this.getString(R.string.waybill_detail_status_pending_cancel, statusName);
        }
        this.statusView.setText(statusName);
        this.payView.setText(WaybillUi.payText(this, this.waybill.getPayStatus()));

        String pickupCode = this.waybill.getPickupCode();
        boolean hasPickupCode = pickupCode != null && !pickupCode.isEmpty();
        this.pickupCodeRow.setVisibility(hasPickupCode ? View.VISIBLE : View.GONE);
        this.pickupCodeView.setText(hasPickupCode ? pickupCode : "");

        String receiverCode = this.waybill.getReceiverCode();
        boolean hasReceiverCode = receiverCode != null && !receiverCode.isEmpty();
        this.receiverCodeRow.setVisibility(hasReceiverCode ? View.VISIBLE : View.GONE);
        this.receiverCodeView.setText(hasReceiverCode ? receiverCode : "");
        this.receiverCodeHint.setVisibility(
                hasReceiverCode && !this.waybill.isOwner() ? View.VISIBLE : View.GONE);

        this.senderView.setText(this.waybill.getSender().fullAddress());
        this.senderContactView.setText(this.contactOf(this.waybill.getSender()));
        this.receiverView.setText(this.waybill.getReceiver().fullAddress());
        this.receiverContactView.setText(this.contactOf(this.waybill.getReceiver()));

        this.itemView.setText(this.waybill.getItemName());
        this.weightView.setText(this.getString(R.string.waybill_detail_weight_format,
                String.valueOf(this.waybill.getItemWeight())));
        String insuranceName = this.waybill.getInsuranceProductName();
        this.declaredView.setText(this.getString(R.string.waybill_detail_declared_format,
                insuranceName == null || insuranceName.isEmpty()
                        ? this.getString(R.string.order_create_insurance_none) : insuranceName));
        String remark = this.waybill.getRemark();
        this.remarkView.setText(remark == null || remark.isEmpty()
                ? this.getString(R.string.waybill_detail_no_remark)
                : this.getString(R.string.waybill_detail_remark_format, remark));

        this.freightView.setText(WaybillUi.money(this.waybill.getFreightAmount()));
        this.insuredView.setText(WaybillUi.money(this.waybill.getInsurancePremiumAmount()));
        this.totalView.setText(WaybillUi.money(this.waybill.getTotalAmount()));
        this.renderClaim();

        boolean showPay = this.paidJustNow || this.canPay();
        this.payButton.setVisibility(showPay ? View.VISIBLE : View.GONE);
        this.payButton.setText(this.paidJustNow
                ? R.string.waybill_detail_done : R.string.waybill_detail_pay);
        this.cancelButton.setVisibility(this.paidJustNow || !this.canCancel()
                ? View.GONE : View.VISIBLE);
        if (this.paidJustNow) {
            this.statusView.setText(R.string.waybill_detail_status_paid);
        }
    }

    private void loadClaim() {
        if (this.waybill == null) {
            return;
        }
        this.api.listClaims(1, 50, result -> {
            if (!result.isSuccess() || result.getData() == null) {
                return;
            }
            Claim found = null;
            for (Claim claim : result.getData()) {
                if (this.waybillId.equals(claim.getWaybillId())) {
                    found = claim;
                    break;
                }
            }
            this.latestClaim = found;
            this.renderClaim();
        });
    }

    private void renderClaim() {
        if (this.waybill == null) {
            return;
        }
        boolean eligible = this.waybill.isClaimable();
        if (this.latestClaim != null) {
            this.claimRow.setVisibility(View.VISIBLE);
            this.claimView.setText(this.getString(R.string.waybill_detail_claim_status,
                    this.latestClaim.getClaimNo(),
                    this.claimStatusText(this.latestClaim.getStatus())));
            boolean reapply = eligible
                    && (this.latestClaim.getStatus() == 3 || this.latestClaim.getStatus() == 4);
            this.claimButton.setVisibility(reapply ? View.VISIBLE : View.GONE);
            this.claimButton.setText(R.string.waybill_detail_claim_reapply);
            return;
        }
        if (eligible) {
            this.claimRow.setVisibility(View.VISIBLE);
            this.claimView.setText("");
            this.claimButton.setVisibility(View.VISIBLE);
            this.claimButton.setText(R.string.waybill_detail_claim_apply);
            return;
        }
        this.claimRow.setVisibility(View.GONE);
    }

    /** 后端下发的赔付来源：2 表示基础承运责任。 */
    private boolean isBaseLiability() {
        return this.waybill.getClaimCoverageSource() == 2;
    }

    private String claimStatusText(int status) {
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

    private void renderTraces(List<WaybillTrace> traces) {
        this.traceContainer.removeAllViews();
        if (traces == null || traces.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.waybill_detail_no_trace);
            empty.setTextColor(ContextCompat.getColor(this, R.color.fish_text_secondary));
            empty.setTextSize(13);
            int pad = Math.round(8 * this.getResources().getDisplayMetrics().density);
            empty.setPadding(0, pad, 0, pad);
            this.traceContainer.addView(empty);
            return;
        }
        for (int i = traces.size() - 1; i >= 0; i--) {
            WaybillTrace trace = traces.get(i);
            View item = this.getLayoutInflater()
                    .inflate(R.layout.item_trace, this.traceContainer, false);
            TextView actionView = item.findViewById(R.id.tv_trace_action);
            TextView metaView = item.findViewById(R.id.tv_trace_meta);
            actionView.setText(trace.getActionName() == null || trace.getActionName().isEmpty()
                    ? this.getString(R.string.waybill_detail_unknown_action)
                    : trace.getActionName());
            String meta = WaybillUi.formatTime(trace.getOccurredAt());
            String site = trace.getSiteName();
            if (site == null || site.isEmpty()) {
                site = trace.getSiteCode();
            }
            if (site != null && !site.isEmpty()) {
                meta = meta + "  " + site;
            }
            if (trace.getOperatorName() != null && !trace.getOperatorName().isEmpty()) {
                meta = meta + "  " + trace.getOperatorName();
            }
            metaView.setText(meta);
            this.traceContainer.addView(item);
        }
    }

    private void openPayment() {
        this.paymentLauncher.launch(PaymentActivity.newIntent(this, this.waybill.getWaybillId(),
                this.waybill.getWaybillNo(), this.waybill.getTotalAmount()));
    }

    private void showCancelDialog() {
        this.api.listCancelReasons(result -> {
            if (!result.isSuccess() || result.getData() == null
                    || result.getData().isEmpty()) {
                Toast.makeText(this,
                        getString(R.string.waybill_detail_cancel_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            List<CancelReason> reasons = result.getData();
            String[] names = new String[reasons.size()];
            for (int i = 0; i < reasons.size(); i++) {
                names[i] = reasons.get(i).getReasonName();
            }
            int[] selected = {0};
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.waybill_detail_cancel_title)
                    .setSingleChoiceItems(names, 0, (dialog, which) -> selected[0] = which)
                    .setNegativeButton(R.string.waybill_detail_cancel_dismiss, null)
                    .setPositiveButton(R.string.waybill_detail_cancel_confirm,
                            (dialog, which) -> this.cancel(
                                    reasons.get(selected[0]).getCancelReasonId()));
            if (this.waybill.getStatus() != STATUS_PENDING_PICKUP) {
                builder.setMessage(R.string.waybill_detail_cancel_no_refund);
            }
            builder.show();
        });
    }

    private void cancel(int reasonId) {
        this.api.cancelWaybill(this.waybillId, reasonId, "", result -> {
            if (!result.isSuccess()) {
                Toast.makeText(this,
                        getString(R.string.waybill_detail_cancel_failed, describe(result.getError())),
                        Toast.LENGTH_LONG).show();
                return;
            }
            WaybillCancelResult cancelResult = result.getData();
            boolean pending = cancelResult != null && cancelResult.isPending();
            Toast.makeText(this,
                    pending ? R.string.waybill_detail_cancel_pending
                            : R.string.waybill_detail_cancel_success,
                    Toast.LENGTH_SHORT).show();
            this.load();
        });
    }

    private boolean canPay() {
        return this.waybill.isOwner() && this.waybill.isPayable();
    }

    private boolean canCancel() {
        if (!this.waybill.isOwner() || this.waybill.isCancelPending()) {
            return false;
        }
        if (this.waybill.getBizStatus() != 0 || this.waybill.getExceptionStatus() != 0) {
            return false;
        }
        int status = this.waybill.getStatus();
        return status == STATUS_PENDING_PICKUP
                || status == STATUS_PICKED
                || status == STATUS_IN_TRANSIT
                || status == STATUS_INBOUND;
    }

    private String contactOf(WaybillAddress address) {
        return address.getName() + "  " + address.getPhone();
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
