package com.feseis.fish.ui.payment;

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
import com.feseis.fish.payment.api.PaymentApi;
import com.feseis.fish.payment.api.PaymentApiProvider;
import com.feseis.fish.payment.model.PaymentOrder;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;
import java.util.Locale;

/**
 * 收银台：展示应付金额，选择支付方式并完成模拟支付。
 * 沙箱支付本轮占位；支付成功后静默返回，结果留给订单页展示。
 */
public class PaymentActivity extends AppCompatActivity {

    private static final String EXTRA_WAYBILL_ID = "extra_waybill_id";
    private static final String EXTRA_WAYBILL_NO = "extra_waybill_no";
    private static final String EXTRA_AMOUNT = "extra_amount";
    private static final String EXTRA_PAYMENT_ID = "extra_payment_id";

    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int PAY_STATUS_PENDING = 1;

    private PaymentApi api;
    private String waybillId;
    private String waybillNo;
    private String paymentId;
    private double amount;
    private PaymentOrder pendingOrder;
    private boolean busy;

    private TextView amountView;
    private MaterialButton payButton;
    private CircularProgressIndicator progress;

    public static Intent newIntent(Context context, String waybillId, String waybillNo,
                                   double amount) {
        Intent intent = new Intent(context, PaymentActivity.class);
        intent.putExtra(EXTRA_WAYBILL_ID, waybillId);
        intent.putExtra(EXTRA_WAYBILL_NO, waybillNo);
        intent.putExtra(EXTRA_AMOUNT, amount);
        return intent;
    }

    /** 欠费结清：直接按支付单打开收银台。 */
    public static Intent newIntentForPayment(Context context, String paymentId) {
        Intent intent = new Intent(context, PaymentActivity.class);
        intent.putExtra(EXTRA_PAYMENT_ID, paymentId);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_payment);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.payment_root), (v, insets) -> {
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
        this.api = PaymentApiProvider.get(this);
        this.waybillId = this.getIntent().getStringExtra(EXTRA_WAYBILL_ID);
        this.waybillNo = this.getIntent().getStringExtra(EXTRA_WAYBILL_NO);
        this.paymentId = this.getIntent().getStringExtra(EXTRA_PAYMENT_ID);
        this.amount = this.getIntent().getDoubleExtra(EXTRA_AMOUNT, 0);

        this.amountView = this.findViewById(R.id.tv_payment_amount);
        this.payButton = this.findViewById(R.id.btn_payment_pay);
        this.progress = this.findViewById(R.id.progress_payment);

        this.findViewById(R.id.tv_payment_back).setOnClickListener(v -> this.finish());
        this.findViewById(R.id.row_payment_alipay).setOnClickListener(v -> this.showAlipay());
        this.payButton.setOnClickListener(v -> this.pay());

        this.renderAmount();
        boolean hasWaybill = this.waybillId != null && !this.waybillId.isEmpty();
        boolean hasPayment = this.paymentId != null && !this.paymentId.isEmpty();
        if (!hasWaybill && !hasPayment) {
            Toast.makeText(this, R.string.payment_error_order_missing, Toast.LENGTH_LONG).show();
            this.finish();
            return;
        }
        this.loadPayment();
    }

    private void showAlipay() {
        PaymentOrder order = this.pendingOrder;
        if (order == null) {
            Toast.makeText(this, R.string.payment_error_order_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String qr = order.getQrCode();
        if (qr == null || qr.isBlank()) {
            Toast.makeText(this, R.string.payment_alipay_unavailable,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.payment_alipay_title)
                .setMessage(this.getString(R.string.payment_alipay_message, qr))
                .setPositiveButton(R.string.payment_alipay_check,
                        (dialog, which) -> this.syncAlipay())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void syncAlipay() {
        PaymentOrder order = this.pendingOrder;
        if (order == null) {
            return;
        }
        this.api.sync(order.getPaymentId(), result -> {
            if (this.isFinishing()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(this, R.string.payment_alipay_success, Toast.LENGTH_SHORT).show();
                this.setResult(RESULT_OK);
                this.finish();
                return;
            }
            Toast.makeText(this, this.describe(result.getError()), Toast.LENGTH_LONG).show();
        });
    }

    private void loadPayment() {
        this.setBusy(true, R.string.payment_loading);
        if (this.paymentId != null && !this.paymentId.isEmpty()) {
            this.api.findById(this.paymentId, result -> {
                if (this.isFinishing()) {
                    return;
                }
                if (!result.isSuccess()) {
                    this.onLoadFailed(result.getError());
                    return;
                }
                this.applyOrder(result.getData());
            });
            return;
        }
        this.api.findByBiz(BIZ_TYPE_WAYBILL, this.waybillId, result -> {
            if (this.isFinishing()) {
                return;
            }
            if (!result.isSuccess()) {
                this.onLoadFailed(result.getError());
                return;
            }
            this.applyOrder(this.findPending(result.getData()));
        });
    }

    private void onLoadFailed(AuthError error) {
        this.setBusy(false, R.string.payment_pay_now);
        this.payButton.setEnabled(false);
        Toast.makeText(this, this.describe(error), Toast.LENGTH_LONG).show();
    }

    private void applyOrder(PaymentOrder order) {
        if (order == null) {
            this.setBusy(false, R.string.payment_pay_now);
            this.payButton.setEnabled(false);
            Toast.makeText(this, R.string.payment_error_order_missing, Toast.LENGTH_LONG).show();
            return;
        }
        this.pendingOrder = order;
        this.amount = order.getAmount();
        this.renderAmount();
        this.setBusy(false, R.string.payment_pay_now);
    }

    private void pay() {
        if (this.pendingOrder == null || this.busy) {
            return;
        }
        this.setBusy(true, R.string.payment_paying);
        this.api.mockPay(this.pendingOrder.getPaymentId(), result -> {
            if (!result.isSuccess()) {
                this.setBusy(false, R.string.payment_pay_now);
                Toast.makeText(this, this.describe(result.getError()), Toast.LENGTH_LONG).show();
                return;
            }
            // 静默结束，运单与支付状态留给订单页展示
            this.finish();
        });
    }

    private PaymentOrder findPending(List<PaymentOrder> orders) {
        if (orders == null) {
            return null;
        }
        for (PaymentOrder order : orders) {
            if (order.getStatus() == PAY_STATUS_PENDING) {
                return order;
            }
        }
        return null;
    }

    private void renderAmount() {
        String text = money(this.amount);
        this.amountView.setText(text);
        this.payButton.setText(this.getString(R.string.payment_pay_now, text));
    }

    private void setBusy(boolean busy, int busyTextRes) {
        this.busy = busy;
        this.payButton.setEnabled(!busy);
        if (busy) {
            this.payButton.setText(busyTextRes);
        } else {
            this.payButton.setText(this.getString(R.string.payment_pay_now, money(this.amount)));
        }
        this.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private String describe(AuthError error) {
        if (error == null) {
            return this.getString(R.string.payment_error_generic, "");
        }
        switch (error.getCode()) {
            case "PAYMENT_NOT_FOUND":
            case "PAYMENT_STATUS_INVALID":
                return this.getString(R.string.payment_error_order_missing);
            case AuthError.UNAUTHORIZED:
            case AuthError.TOKEN_EXPIRED:
                return this.getString(R.string.payment_error_unauthorized);
            default:
                String message = error.getMessage() == null ? "" : error.getMessage();
                return this.getString(R.string.payment_error_generic, message);
        }
    }

    private static String money(double amount) {
        return String.format(Locale.CHINA, "¥%.2f", amount);
    }
}
