package com.feseis.fish.ui.payment;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.concurrent.AppExecutors;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.payment.api.PaymentApi;
import com.feseis.fish.payment.api.PaymentApiProvider;
import com.feseis.fish.payment.model.PaymentOrder;
import com.alipay.sdk.app.PayTask;
import com.feseis.fish.payment.support.QrCodeBitmap;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.radiobutton.MaterialRadioButton;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 收银台：模拟渠道立即到账；支付宝沙箱展示二维码，支付后主动查单入账。
 * 渠道由下单时决定，本页只做展示与分流，不提供切换。
 */
public class PaymentActivity extends AppCompatActivity {

    private static final String EXTRA_WAYBILL_ID = "extra_waybill_id";
    private static final String EXTRA_WAYBILL_NO = "extra_waybill_no";
    private static final String EXTRA_AMOUNT = "extra_amount";
    private static final String EXTRA_PAYMENT_ID = "extra_payment_id";

    private static final int BIZ_TYPE_WAYBILL = 1;
    private static final int PAY_STATUS_PENDING = 1;
    private static final int CHANNEL_MOCK = 1;
    private static final int CHANNEL_ALIPAY = 2;
    private static final int PAY_STATUS_PAID = 2;
    private static final int PAY_STATUS_CLOSED = 4;
    private static final int QR_SIZE_DP = 220;

    private PaymentApi api;
    private String waybillId;
    private String waybillNo;
    private String paymentId;
    private BigDecimal amount = BigDecimal.ZERO;
    private PaymentOrder pendingOrder;
    private boolean busy;

    private TextView amountView;
    private MaterialButton payButton;
    private CircularProgressIndicator progress;
    private MaterialRadioButton mockRadio;
    private MaterialRadioButton alipayRadio;
    private View qrCard;
    private ImageView qrImage;

    public static Intent newIntent(Context context, String waybillId, String waybillNo,
                                   BigDecimal amount) {
        Intent intent = new Intent(context, PaymentActivity.class);
        intent.putExtra(EXTRA_WAYBILL_ID, waybillId);
        intent.putExtra(EXTRA_WAYBILL_NO, waybillNo);
        intent.putExtra(EXTRA_AMOUNT, amount == null ? "0" : amount.toPlainString());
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
        this.amount = parseAmount(this.getIntent().getStringExtra(EXTRA_AMOUNT));

        this.amountView = this.findViewById(R.id.tv_payment_amount);
        this.payButton = this.findViewById(R.id.btn_payment_pay);
        this.progress = this.findViewById(R.id.progress_payment);
        this.mockRadio = this.findViewById(R.id.rb_payment_mock);
        this.alipayRadio = this.findViewById(R.id.rb_payment_alipay);
        this.qrCard = this.findViewById(R.id.card_payment_qr);
        this.qrImage = this.findViewById(R.id.iv_payment_qr);

        this.findViewById(R.id.tv_payment_back).setOnClickListener(v -> this.finish());
        this.findViewById(R.id.row_payment_mock).setOnClickListener(
                v -> this.switchChannel(CHANNEL_MOCK));
        this.findViewById(R.id.row_payment_alipay).setOnClickListener(
                v -> this.switchChannel(CHANNEL_ALIPAY));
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

    /** 切换渠道：关闭当前待支付单并新建目标渠道支付单。 */
    private void switchChannel(int channel) {
        PaymentOrder order = this.pendingOrder;
        if (order == null || this.busy || !order.isPayable()) {
            return;
        }
        if (order.getPayChannel() == channel) {
            if (channel == CHANNEL_ALIPAY) {
                this.startAlipay(order);
            }
            return;
        }
        this.setBusy(true, R.string.payment_switching);
        this.api.switchChannel(order.getPaymentId(), channel, result -> {
            if (this.isFinishing()) {
                return;
            }
            this.setBusy(false, R.string.payment_pay_now);
            if (!result.isSuccess() || result.getData() == null) {
                Toast.makeText(this, this.describe(result.getError()), Toast.LENGTH_LONG).show();
                this.renderChannel(order);
                return;
            }
            PaymentOrder switched = result.getData();
            this.applyOrder(switched);
            if (channel == CHANNEL_ALIPAY && switched.isPayable()) {
                this.startAlipay(switched);
            }
        });
    }

    /** 拉起沙箱支付宝；失败或取消时保留二维码作为兜底。 */
    private void startAlipay(PaymentOrder order) {
        this.setBusy(true, R.string.payment_paying);
        this.api.appPay(order.getPaymentId(), result -> {
            if (this.isFinishing()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null
                    || result.getData().isEmpty()) {
                this.setBusy(false, R.string.payment_pay_now);
                Toast.makeText(this, this.describe(result.getError()), Toast.LENGTH_LONG).show();
                return;
            }
            String orderStr = result.getData();
            AppExecutors.io(() -> {
                PayTask payTask = new PayTask(PaymentActivity.this);
                Map<String, String> payResult = payTask.payV2(orderStr, true);
                AppExecutors.main(() -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    this.handleAlipayResult(payResult);
                });
            });
        });
    }

    private void handleAlipayResult(Map<String, String> result) {
        String status = result == null ? "" : result.get("resultStatus");
        if ("9000".equals(status)) {
            this.syncAlipay();
            return;
        }
        this.setBusy(false, R.string.payment_pay_now);
        if ("6001".equals(status)) {
            Toast.makeText(this, R.string.payment_alipay_cancel, Toast.LENGTH_SHORT).show();
            return;
        }
        String memo = result == null || result.get("memo") == null
                ? "" : result.get("memo");
        Toast.makeText(this, this.getString(R.string.payment_alipay_failed, memo),
                Toast.LENGTH_LONG).show();
    }

    private void syncAlipay() {
        PaymentOrder order = this.pendingOrder;
        if (order == null) {
            return;
        }
        this.setBusy(true, R.string.payment_paying);
        this.api.sync(order.getPaymentId(), result -> {
            if (this.isFinishing()) {
                return;
            }
            int status = result.isSuccess() && result.getData() != null
                    ? result.getData().getStatus() : 0;
            if (status == PAY_STATUS_PAID) {
                Toast.makeText(this, R.string.payment_alipay_success, Toast.LENGTH_SHORT).show();
                this.setResult(RESULT_OK);
                this.finish();
                return;
            }
            this.setBusy(false, R.string.payment_pay_now);
            if (result.isSuccess()) {
                Toast.makeText(this, status == PAY_STATUS_CLOSED
                                ? R.string.payment_expired_processing
                                : R.string.payment_alipay_pending,
                        Toast.LENGTH_LONG).show();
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
            List<PaymentOrder> orders = result.getData();
            PaymentOrder pending = this.findPending(orders);
            if (pending == null && this.hasPaid(orders)) {
                Toast.makeText(this, R.string.payment_already_paid, Toast.LENGTH_LONG).show();
                this.setResult(RESULT_OK);
                this.finish();
                return;
            }
            this.applyOrder(pending);
        });
    }

    private boolean hasPaid(List<PaymentOrder> orders) {
        if (orders == null) {
            return false;
        }
        for (PaymentOrder order : orders) {
            if (order.getStatus() == PAY_STATUS_PAID) {
                return true;
            }
        }
        return false;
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
            Toast.makeText(this, R.string.payment_expired_processing,
                    Toast.LENGTH_LONG).show();
            return;
        }
        this.pendingOrder = order;
        this.amount = order.getAmount();
        this.renderAmount();
        this.setBusy(false, R.string.payment_pay_now);
        if (!order.isPayable()) {
            this.mockRadio.setChecked(false);
            this.alipayRadio.setChecked(false);
            this.qrCard.setVisibility(View.GONE);
            this.qrImage.setImageDrawable(null);
            this.payButton.setEnabled(false);
            this.payButton.setText(R.string.payment_expired_processing);
            Toast.makeText(this, R.string.payment_expired_processing,
                    Toast.LENGTH_LONG).show();
            return;
        }
        this.renderChannel(order);
    }

    /** 支付宝单展示二维码；二维码为空说明支付单已失效。 */
    private void renderChannel(PaymentOrder order) {
        boolean alipay = order.getPayChannel() == CHANNEL_ALIPAY;
        this.mockRadio.setChecked(!alipay);
        this.alipayRadio.setChecked(alipay);
        if (!alipay) {
            this.qrCard.setVisibility(View.GONE);
            this.qrImage.setImageDrawable(null);
            return;
        }
        int size = Math.round(QR_SIZE_DP * this.getResources().getDisplayMetrics().density);
        Bitmap bitmap = QrCodeBitmap.of(order.getQrCode(), size);
        if (bitmap == null) {
            this.qrCard.setVisibility(View.GONE);
            this.qrImage.setImageDrawable(null);
            this.payButton.setEnabled(false);
            Toast.makeText(this, R.string.payment_qr_unavailable, Toast.LENGTH_LONG).show();
            return;
        }
        this.qrImage.setImageBitmap(bitmap);
        this.qrCard.setVisibility(View.VISIBLE);
    }

    private void pay() {
        if (this.pendingOrder == null || this.busy || !this.pendingOrder.isPayable()) {
            return;
        }
        if (this.pendingOrder.getPayChannel() == CHANNEL_ALIPAY) {
            this.syncAlipay();
            return;
        }
        this.setBusy(true, R.string.payment_paying);
        this.api.mockPay(this.pendingOrder.getPaymentId(), result -> {
            if (!result.isSuccess()) {
                this.setBusy(false, R.string.payment_pay_now);
                Toast.makeText(this, this.describe(result.getError()), Toast.LENGTH_LONG).show();
                return;
            }
            // 返回结果给上一页，由订单列表/详情自行刷新
            this.setResult(RESULT_OK);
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
        this.setPayLabel();
    }

    private void setBusy(boolean busy, int busyTextRes) {
        this.busy = busy;
        this.payButton.setEnabled(!busy);
        if (busy) {
            this.payButton.setText(busyTextRes);
        } else {
            this.setPayLabel();
        }
        this.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void setPayLabel() {
        if (this.pendingOrder != null && this.pendingOrder.getPayChannel() == CHANNEL_ALIPAY) {
            this.payButton.setText(R.string.payment_alipay_check);
        } else {
            this.payButton.setText(this.getString(R.string.payment_pay_now, money(this.amount)));
        }
    }

    private String describe(AuthError error) {
        if (error == null) {
            return this.getString(R.string.payment_error_generic, "");
        }
        switch (error.getCode()) {
            case "PAYMENT_EXPIRED":
                return this.getString(R.string.payment_expired_processing);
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

    private static String money(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        return "¥" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static BigDecimal parseAmount(String raw) {
        if (raw == null || raw.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
