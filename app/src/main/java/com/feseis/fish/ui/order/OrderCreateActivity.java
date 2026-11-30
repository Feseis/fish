package com.feseis.fish.ui.order;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.model.UserProfile;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.ItemCategory;
import com.feseis.fish.logistics.model.PriceQuote;
import com.feseis.fish.logistics.model.UserAddress;
import com.feseis.fish.logistics.model.WaybillDraft;
import com.feseis.fish.logistics.store.ShipmentDraftStore;
import com.feseis.fish.ui.payment.PaymentActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 填写寄件信息：展示寄收地址摘要，填写物品信息，试算后确认下单并跳转支付页。
 */
public class OrderCreateActivity extends AppCompatActivity {

    private static final Pattern ADCODE_PATTERN = Pattern.compile("^\\d{6}$");
    private static final Pattern WEIGHT_PATTERN = Pattern.compile("^\\d{1,7}(\\.\\d{1,3})?$");
    private static final Pattern VALUE_PATTERN = Pattern.compile("^\\d{1,8}(\\.\\d{1,2})?$");

    private static final int PAY_METHOD_PREPAID = 1;
    private static final int PAY_CHANNEL_MOCK = 1;
    private static final int PAY_CHANNEL_ALIPAY = 2;

    private LogisticsApi api;
    private UserAddress sender;
    private UserAddress receiver;
    private String boundName = "";

    private TextInputLayout itemNameLayout;
    private TextInputEditText itemNameInput;
    private ChipGroup categoryGroup;
    private TextInputEditText weightInput;
    private TextInputLayout weightLayout;
    private TextInputEditText declaredInput;
    private TextInputLayout declaredLayout;
    private TextInputEditText remarkInput;
    private View quoteCard;
    private TextView freightView;
    private TextView insuredFeeView;
    private TextView totalView;
    private MaterialButton quoteButton;
    private CircularProgressIndicator progress;
    private TextView channelMockState;
    private TextView channelAlipayState;
    private int selectedPayChannel = PAY_CHANNEL_MOCK;

    private PriceQuote lastQuote;
    private BigDecimal lastWeight;
    private BigDecimal lastDeclared;
    private Integer selectedCategoryId;
    private boolean busy;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_order_create);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.order_create_root), (v, insets) -> {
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
        ShipmentDraftStore draft = ShipmentDraftStore.get();
        this.sender = draft.getSender();
        this.receiver = draft.getReceiver();

        this.bindViews();
        if (!this.isAddressUsable(this.sender) || !this.isAddressUsable(this.receiver)) {
            Toast.makeText(this, R.string.order_create_error_address, Toast.LENGTH_LONG).show();
            this.finish();
            return;
        }
        this.renderSummary();
        this.loadBoundIdentity();
        this.loadCategories();
    }

    private void bindViews() {
        this.findViewById(R.id.tv_order_create_back).setOnClickListener(v -> this.finish());

        this.itemNameInput = this.findViewById(R.id.et_order_item_name);
        this.itemNameLayout = this.findViewById(R.id.til_order_item_name);
        this.categoryGroup = this.findViewById(R.id.cg_order_category);
        this.categoryGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                this.selectedCategoryId = null;
                return;
            }
            View chip = group.findViewById(checkedIds.get(0));
            if (chip != null && chip.getTag() instanceof Integer) {
                this.selectedCategoryId = (Integer) chip.getTag();
            }
        });
        this.weightInput = this.findViewById(R.id.et_order_weight);
        this.weightLayout = this.findViewById(R.id.til_order_weight);
        this.declaredInput = this.findViewById(R.id.et_order_declared);
        this.declaredLayout = this.findViewById(R.id.til_order_declared);
        this.remarkInput = this.findViewById(R.id.et_order_remark);
        this.quoteCard = this.findViewById(R.id.card_order_quote);
        this.freightView = this.findViewById(R.id.tv_order_freight);
        this.insuredFeeView = this.findViewById(R.id.tv_order_insured_fee);
        this.totalView = this.findViewById(R.id.tv_order_total);
        this.quoteButton = this.findViewById(R.id.btn_order_quote);
        this.progress = this.findViewById(R.id.progress_order_quote);

        this.quoteButton.setOnClickListener(v -> {
            if (this.lastQuote == null) {
                this.quote();
            } else {
                this.submitOrder();
            }
        });
        this.findViewById(R.id.row_order_pay_collect).setOnClickListener(v ->
                Toast.makeText(this, R.string.order_create_pay_collect_unavailable,
                        Toast.LENGTH_SHORT).show());
        this.channelMockState = this.findViewById(R.id.tv_order_channel_mock_state);
        this.channelAlipayState = this.findViewById(R.id.tv_order_channel_alipay_state);
        this.findViewById(R.id.row_order_channel_mock).setOnClickListener(
                v -> this.selectPayChannel(PAY_CHANNEL_MOCK));
        this.findViewById(R.id.row_order_channel_alipay).setOnClickListener(
                v -> this.selectPayChannel(PAY_CHANNEL_ALIPAY));
        this.resetQuoteOnEdit(this.weightInput);
        this.resetQuoteOnEdit(this.declaredInput);
        this.selectPayChannel(PAY_CHANNEL_MOCK);
    }

    private void selectPayChannel(int channel) {
        this.selectedPayChannel = channel;
        boolean alipay = channel == PAY_CHANNEL_ALIPAY;
        this.channelMockState.setText(alipay
                ? "" : this.getString(R.string.order_create_pay_selected));
        this.channelAlipayState.setText(alipay
                ? this.getString(R.string.order_create_pay_selected) : "");
    }

    private void renderSummary() {
        TextView senderAddress = this.findViewById(R.id.tv_order_sender_address);
        TextView senderContact = this.findViewById(R.id.tv_order_sender_contact);
        TextView receiverAddress = this.findViewById(R.id.tv_order_receiver_address);
        TextView receiverContact = this.findViewById(R.id.tv_order_receiver_contact);

        senderAddress.setText(this.sender.fullAddress());
        senderContact.setText(this.senderContactText());
        receiverAddress.setText(this.receiver.fullAddress());
        receiverContact.setText(this.contactOf(this.receiver));
    }

    private void loadBoundIdentity() {
        AuthApiProvider.get().getProfile(result -> {
            if (this.isFinishing() || !result.isSuccess() || result.getData() == null) {
                return;
            }
            UserProfile profile = result.getData();
            String name = profile.getRealName();
            if (name == null || name.isEmpty()) {
                name = profile.getNickname();
            }
            this.boundName = name == null ? "" : name;
            this.renderSummary();
        });
    }

    private String senderContactText() {
        String name = this.boundName.isEmpty()
                ? this.sender.getContactName() : this.boundName;
        if (name == null) {
            name = "";
        }
        String phone = "";
        if (SessionStore.get().getSession() != null) {
            phone = SessionStore.get().getSession().getPhone();
            if (phone == null) {
                phone = "";
            }
        }
        if (phone.isEmpty()) {
            return name;
        }
        return this.getString(R.string.order_create_sender_bound, name, phone);
    }

    private void loadCategories() {
        this.api.listItemCategories(result -> {
            if (!result.isSuccess() || result.getData() == null) {
                return;
            }
            this.renderCategories(result.getData());
        });
    }

    private void renderCategories(List<ItemCategory> categories) {
        this.categoryGroup.removeAllViews();
        for (ItemCategory category : categories) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(category.getCategoryName());
            chip.setCheckable(true);
            chip.setTag(category.getItemCategoryId());
            this.categoryGroup.addView(chip);
        }
        if (!categories.isEmpty()) {
            Chip first = (Chip) this.categoryGroup.getChildAt(0);
            first.setChecked(true);
            this.selectedCategoryId = categories.get(0).getItemCategoryId();
        }
    }

    private void quote() {
        this.weightLayout.setError(null);
        this.declaredLayout.setError(null);

        BigDecimal weight = this.readWeight();
        if (weight == null) {
            return;
        }
        BigDecimal declaredValue = this.readDeclaredValue();
        if (declaredValue == null) {
            return;
        }

        this.setBusyWithText(R.string.order_create_quoting);
        this.api.quote(this.sender.getAdcode(), this.receiver.getAdcode(),
                weight.doubleValue(), declaredValue.doubleValue(), result -> {
                    this.setBusy(false);
                    if (result.isSuccess()) {
                        this.lastQuote = result.getData();
                        this.lastWeight = weight;
                        this.lastDeclared = declaredValue;
                        this.renderQuote(result.getData());
                        return;
                    }
                    Toast.makeText(this, this.describeQuoteError(result.getError()),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void submitOrder() {
        String itemName = text(this.itemNameInput);
        if (itemName.isEmpty()) {
            this.itemNameLayout.setError(this.getString(R.string.order_create_error_item_name));
            return;
        }
        this.itemNameLayout.setError(null);

        WaybillDraft draft = new WaybillDraft(this.sender, this.receiver, itemName,
                this.selectedCategoryId, this.lastWeight.doubleValue(),
                this.lastDeclared.doubleValue(), PAY_METHOD_PREPAID, this.selectedPayChannel,
                text(this.remarkInput));

        this.setBusyWithText(R.string.order_create_submitting);
        this.api.createWaybill(draft, result -> {
            if (!result.isSuccess()) {
                this.setBusy(false);
                Toast.makeText(this, this.describeWaybillError(result.getError()),
                        Toast.LENGTH_LONG).show();
                return;
            }
            ShipmentDraftStore.get().clear();
            Intent intent = PaymentActivity.newIntent(this,
                    result.getData().getWaybillId(),
                    result.getData().getWaybillNo(),
                    result.getData().getTotalAmount());
            this.startActivity(intent);
            this.finish();
        });
    }

    private BigDecimal readWeight() {
        String raw = text(this.weightInput);
        if (!WEIGHT_PATTERN.matcher(raw).matches() || new BigDecimal(raw).signum() <= 0) {
            this.weightLayout.setError(this.getString(R.string.order_create_error_weight));
            return null;
        }
        return new BigDecimal(raw);
    }

    private BigDecimal readDeclaredValue() {
        String raw = text(this.declaredInput);
        if (raw.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (!VALUE_PATTERN.matcher(raw).matches()) {
            this.declaredLayout.setError(this.getString(R.string.order_create_error_declared));
            return null;
        }
        return new BigDecimal(raw);
    }

    private void renderQuote(PriceQuote quote) {
        this.freightView.setText(money(quote.getFreightAmount()));
        this.insuredFeeView.setText(money(quote.getInsuredFee()));
        this.totalView.setText(money(quote.getTotalAmount()));
        this.quoteCard.setVisibility(View.VISIBLE);
        this.quoteButton.setText(R.string.order_create_submit);
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        this.quoteButton.setEnabled(!busy);
        this.quoteButton.setText(this.lastQuote == null
                ? R.string.order_create_quote : R.string.order_create_submit);
        this.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void setBusyWithText(int textRes) {
        this.busy = true;
        this.quoteButton.setEnabled(false);
        this.quoteButton.setText(textRes);
        this.progress.setVisibility(View.VISIBLE);
    }

    private String describeQuoteError(AuthError error) {
        if (error == null) {
            return this.getString(R.string.order_create_error_generic, "");
        }
        switch (error.getCode()) {
            case "PRICE_RULE_MISSING":
                return this.getString(R.string.order_create_error_price_rule);
            case "INSURANCE_RULE_MISSING":
                return this.getString(R.string.order_create_error_insurance_rule);
            case "INSURANCE_LIMIT_EXCEEDED":
                return this.getString(R.string.order_create_error_insurance_limit);
            case AuthError.UNAUTHORIZED:
            case AuthError.TOKEN_EXPIRED:
                return this.getString(R.string.order_create_error_unauthorized);
            default:
                String message = error.getMessage() == null ? "" : error.getMessage();
                return this.getString(R.string.order_create_error_generic, message);
        }
    }

    private String describeWaybillError(AuthError error) {
        if (error == null) {
            return this.getString(R.string.order_create_error_generic, "");
        }
        switch (error.getCode()) {
            case "DELIVERY_AREA_UNCOVERED":
                return this.getString(R.string.order_create_error_uncovered);
            case "PAYMENT_UNAVAILABLE":
                return this.getString(R.string.order_create_error_payment_unavailable);
            case "PRICE_RULE_MISSING":
                return this.getString(R.string.order_create_error_price_rule);
            case "INSURANCE_LIMIT_EXCEEDED":
                return this.getString(R.string.order_create_error_insurance_limit);
            case AuthError.UNAUTHORIZED:
            case AuthError.TOKEN_EXPIRED:
                return this.getString(R.string.order_create_error_unauthorized);
            default:
                String message = error.getMessage() == null ? "" : error.getMessage();
                return this.getString(R.string.order_create_error_generic, message);
        }
    }

    private boolean isAddressUsable(UserAddress address) {
        return address != null
                && ADCODE_PATTERN.matcher(address.getAdcode()).matches()
                && !address.getProvince().isEmpty()
                && !address.getCity().isEmpty()
                && !address.getDistrict().isEmpty()
                && !address.getPoiId().isEmpty();
    }

    private void resetQuoteOnEdit(TextInputEditText input) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                OrderCreateActivity.this.lastQuote = null;
                OrderCreateActivity.this.quoteCard.setVisibility(View.GONE);
                if (!OrderCreateActivity.this.busy) {
                    OrderCreateActivity.this.quoteButton.setText(R.string.order_create_quote);
                }
            }
        });
    }

    private String contactOf(UserAddress address) {
        return address.getContactName() + "  " + address.getContactPhone();
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private static String money(double amount) {
        return String.format(Locale.CHINA, "¥%.2f", amount);
    }
}
