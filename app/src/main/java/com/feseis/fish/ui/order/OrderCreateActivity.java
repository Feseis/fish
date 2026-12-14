package com.feseis.fish.ui.order;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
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
import com.feseis.fish.logistics.model.InsuranceProduct;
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
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 填写寄件信息：展示寄收地址摘要，填写物品信息，试算后确认下单并跳转支付页。
 */
public class OrderCreateActivity extends AppCompatActivity {

    private static final Pattern ADCODE_PATTERN = Pattern.compile("^\\d{6}$");
    private static final Pattern WEIGHT_PATTERN = Pattern.compile("^\\d{1,7}(\\.\\d{1,3})?$");

    private static final int PAY_METHOD_PREPAID = 1;
    private static final int PAY_CHANNEL_MOCK = 1;

    public static final String EXTRA_AI_PREFILL = "extra_ai_prefill";
    public static final String EXTRA_AI_ITEM_NAME = "extra_ai_item_name";
    public static final String EXTRA_AI_CATEGORY_ID = "extra_ai_category_id";
    public static final String EXTRA_AI_WEIGHT = "extra_ai_weight";
    public static final String EXTRA_AI_REMARK = "extra_ai_remark";

    private LogisticsApi api;
    private UserAddress sender;
    private UserAddress receiver;
    private String boundName = "";
    private boolean aiPrefill;
    private Integer aiCategoryId;

    private TextInputLayout itemNameLayout;
    private TextInputEditText itemNameInput;
    private RadioGroup categoryGroup;
    private TextInputEditText weightInput;
    private TextInputLayout weightLayout;
    private ChipGroup insuranceGroup;
    private TextView insuranceHint;
    private TextInputEditText remarkInput;
    private View quoteCard;
    private TextView freightView;
    private TextView insuredFeeView;
    private TextView totalView;
    private TextView quoteErrorView;
    private MaterialButton submitButton;
    private CircularProgressIndicator progress;

    private PriceQuote lastQuote;
    private BigDecimal lastWeight;
    private Integer selectedCategoryId;
    private InsuranceProduct selectedInsurance;
    private final List<InsuranceProduct> insuranceProducts = new ArrayList<>();
    private boolean quoteInFlight;
    private boolean submitting;
    private int quoteRequestSeq;
    private final Handler quoteHandler = new Handler(Looper.getMainLooper());
    private Runnable quoteRunnable;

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
        this.showQuotePlaceholder();
        this.applyAiPrefill();
        if (!this.isAddressUsable(this.sender) || !this.isAddressUsable(this.receiver)) {
            Toast.makeText(this, R.string.order_create_error_address, Toast.LENGTH_LONG).show();
            this.finish();
            return;
        }
        this.renderSummary();
        this.loadBoundIdentity();
        this.loadCategories();
        this.loadInsuranceProducts();
    }

    private void bindViews() {
        this.findViewById(R.id.tv_order_create_back).setOnClickListener(v -> this.finish());

        this.itemNameInput = this.findViewById(R.id.et_order_item_name);
        this.itemNameLayout = this.findViewById(R.id.til_order_item_name);
        this.categoryGroup = this.findViewById(R.id.rg_order_category);
        this.categoryGroup.setOnCheckedChangeListener((group, checkedId) -> {
            View radio = group.findViewById(checkedId);
            this.selectedCategoryId = radio != null && radio.getTag() instanceof Integer
                    ? (Integer) radio.getTag() : null;
        });
        this.weightInput = this.findViewById(R.id.et_order_weight);
        this.weightLayout = this.findViewById(R.id.til_order_weight);
        this.insuranceGroup = this.findViewById(R.id.cg_order_insurance);
        this.insuranceHint = this.findViewById(R.id.tv_order_insurance_hint);
        this.insuranceGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            this.selectedInsurance = null;
            if (!checkedIds.isEmpty()) {
                View chip = group.findViewById(checkedIds.get(0));
                if (chip != null && chip.getTag() instanceof InsuranceProduct) {
                    this.selectedInsurance = (InsuranceProduct) chip.getTag();
                }
            }
            this.renderInsuranceHint();
            if (this.lastQuote != null && this.lastWeight != null) {
                BigDecimal current = this.readWeightOrNull();
                if (current != null && current.compareTo(this.lastWeight) == 0) {
                    this.renderQuote(this.lastQuote);
                }
            }
        });
        this.remarkInput = this.findViewById(R.id.et_order_remark);
        this.quoteCard = this.findViewById(R.id.card_order_quote);
        this.freightView = this.findViewById(R.id.tv_order_freight);
        this.insuredFeeView = this.findViewById(R.id.tv_order_insured_fee);
        this.totalView = this.findViewById(R.id.tv_order_total);
        this.quoteErrorView = this.findViewById(R.id.tv_order_quote_error);
        this.submitButton = this.findViewById(R.id.btn_order_submit);
        this.progress = this.findViewById(R.id.progress_order_quote);

        this.submitButton.setText(R.string.order_create_submit);
        this.submitButton.setOnClickListener(v -> this.submitOrder());
        this.findViewById(R.id.row_order_pay_collect).setOnClickListener(v ->
                Toast.makeText(this, R.string.order_create_pay_collect_unavailable,
                        Toast.LENGTH_SHORT).show());
        this.weightInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                OrderCreateActivity.this.onWeightChanged();
            }
        });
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
        MaterialRadioButton first = null;
        MaterialRadioButton aiMatch = null;
        for (ItemCategory category : categories) {
            MaterialRadioButton radio = new MaterialRadioButton(this);
            radio.setId(View.generateViewId());
            radio.setText(category.getCategoryName());
            radio.setTag(category.getItemCategoryId());
            radio.setMinHeight(this.dp(48));
            radio.setPadding(this.dp(4), this.dp(8), this.dp(4), this.dp(8));
            this.categoryGroup.addView(radio, new RadioGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if (first == null) {
                first = radio;
            }
            if (this.aiPrefill && this.aiCategoryId != null
                    && this.aiCategoryId == category.getItemCategoryId()) {
                aiMatch = radio;
            }
        }
        MaterialRadioButton checked = aiMatch != null ? aiMatch : first;
        if (checked != null) {
            checked.setChecked(true);
            this.selectedCategoryId = (Integer) checked.getTag();
        }
    }

    /** 智能下单带来的物品信息预填；只回填，不自动提交。 */
    private void applyAiPrefill() {
        Intent intent = this.getIntent();
        if (intent == null || !intent.getBooleanExtra(EXTRA_AI_PREFILL, false)) {
            return;
        }
        this.aiPrefill = true;
        if (intent.hasExtra(EXTRA_AI_CATEGORY_ID)) {
            this.aiCategoryId = intent.getIntExtra(EXTRA_AI_CATEGORY_ID, 0);
        }
        String itemName = intent.getStringExtra(EXTRA_AI_ITEM_NAME);
        if (itemName != null && !itemName.trim().isEmpty()) {
            this.itemNameInput.setText(itemName.trim());
        }
        String remark = intent.getStringExtra(EXTRA_AI_REMARK);
        if (remark != null && !remark.trim().isEmpty()) {
            this.remarkInput.setText(remark.trim());
        }
        double weight = intent.getDoubleExtra(EXTRA_AI_WEIGHT, 0);
        if (weight > 0) {
            this.weightInput.setText(
                    BigDecimal.valueOf(weight).stripTrailingZeros().toPlainString());
        }
        Toast.makeText(this, R.string.order_create_ai_prefilled, Toast.LENGTH_LONG).show();
    }

    private void loadInsuranceProducts() {
        this.api.listInsuranceProducts(result -> {
            if (this.isFinishing() || !result.isSuccess() || result.getData() == null) {
                return;
            }
            this.insuranceProducts.clear();
            this.insuranceProducts.addAll(result.getData());
            this.renderInsuranceProducts();
        });
    }

    private void renderInsuranceProducts() {
        this.insuranceGroup.removeAllViews();
        Chip none = new Chip(this);
        none.setId(View.generateViewId());
        none.setText(R.string.order_create_insurance_none);
        none.setCheckable(true);
        none.setTag(null);
        this.insuranceGroup.addView(none);
        none.setChecked(true);
        for (InsuranceProduct product : this.insuranceProducts) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(this.getString(R.string.order_create_insurance_option,
                    product.getProductName(), money(product.getCoverageAmount()),
                    money(product.getPremiumAmount())));
            chip.setCheckable(true);
            chip.setTag(product);
            this.insuranceGroup.addView(chip);
        }
        this.selectedInsurance = null;
        this.renderInsuranceHint();
    }

    private void renderInsuranceHint() {
        if (this.selectedInsurance == null) {
            this.insuranceHint.setText(R.string.order_create_insurance_hint_none);
            return;
        }
        this.insuranceHint.setText(this.getString(R.string.order_create_insurance_hint,
                money(this.selectedInsurance.getCoverageAmount()),
                money(this.selectedInsurance.getPremiumAmount())));
    }

    private void onWeightChanged() {
        this.weightLayout.setError(null);
        if (this.quoteRunnable != null) {
            this.quoteHandler.removeCallbacks(this.quoteRunnable);
            this.quoteRunnable = null;
        }
        this.quoteRequestSeq++;
        this.quoteInFlight = false;
        this.lastQuote = null;
        this.lastWeight = null;
        BigDecimal weight = this.readWeightOrNull();
        if (weight == null) {
            this.showQuotePlaceholder();
            return;
        }
        this.showQuoteLoading();
        this.quoteRunnable = () -> {
            this.quoteRunnable = null;
            this.requestQuote(weight);
        };
        this.quoteHandler.postDelayed(this.quoteRunnable, 400L);
    }

    private void requestQuote(BigDecimal weight) {
        if (this.quoteRunnable != null) {
            this.quoteHandler.removeCallbacks(this.quoteRunnable);
            this.quoteRunnable = null;
        }
        int seq = ++this.quoteRequestSeq;
        this.quoteInFlight = true;
        this.showQuoteLoading();
        this.api.quote(this.sender.getAdcode(), this.receiver.getAdcode(),
                weight.doubleValue(), result -> {
                    if (this.isFinishing() || seq != this.quoteRequestSeq) {
                        return;
                    }
                    this.quoteInFlight = false;
                    if (result.isSuccess()) {
                        this.lastQuote = result.getData();
                        this.lastWeight = weight;
                        this.renderQuote(result.getData());
                        return;
                    }
                    this.lastQuote = null;
                    this.lastWeight = null;
                    this.showQuoteError(result.getError());
                });
    }

    private void submitOrder() {
        if (this.submitting) {
            return;
        }
        String itemName = text(this.itemNameInput);
        if (itemName.isEmpty()) {
            this.itemNameLayout.setError(this.getString(R.string.order_create_error_item_name));
            return;
        }
        this.itemNameLayout.setError(null);

        BigDecimal weight = this.readWeightStrict();
        if (weight == null) {
            return;
        }
        if (this.quoteInFlight || this.lastQuote == null || this.lastWeight == null
                || this.lastWeight.compareTo(weight) != 0) {
            Toast.makeText(this, R.string.order_create_quoting, Toast.LENGTH_SHORT).show();
            if (!this.quoteInFlight) {
                this.requestQuote(weight);
            }
            return;
        }

        Long insuranceProductId = this.selectedInsurance == null
                ? null : this.selectedInsurance.getInsuranceProductId();
        WaybillDraft draft = new WaybillDraft(this.sender, this.receiver, itemName,
                this.selectedCategoryId, this.lastWeight.doubleValue(),
                insuranceProductId, PAY_METHOD_PREPAID, PAY_CHANNEL_MOCK,
                text(this.remarkInput));

        this.submitting = true;
        this.progress.setVisibility(View.VISIBLE);
        this.refreshSubmitState();
        this.api.createWaybill(draft, result -> {
            if (!result.isSuccess()) {
                this.submitting = false;
                this.progress.setVisibility(View.GONE);
                this.refreshSubmitState();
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

    private BigDecimal readWeightOrNull() {
        String raw = text(this.weightInput);
        if (!WEIGHT_PATTERN.matcher(raw).matches() || new BigDecimal(raw).signum() <= 0) {
            return null;
        }
        return new BigDecimal(raw);
    }

    private BigDecimal readWeightStrict() {
        BigDecimal weight = this.readWeightOrNull();
        if (weight == null) {
            this.weightLayout.setError(this.getString(R.string.order_create_error_weight));
            return null;
        }
        this.weightLayout.setError(null);
        return weight;
    }

    private void renderQuote(PriceQuote quote) {
        BigDecimal premium = this.selectedInsurance == null
                ? BigDecimal.ZERO : this.selectedInsurance.getPremiumAmount();
        this.freightView.setText(money(quote.getFreightAmount()));
        this.insuredFeeView.setText(money(premium));
        this.totalView.setText(money(quote.getTotalAmount().add(premium)));
        this.quoteCard.setVisibility(View.VISIBLE);
        this.quoteErrorView.setVisibility(View.GONE);
        this.progress.setVisibility(View.GONE);
        this.refreshSubmitState();
    }

    private void showQuotePlaceholder() {
        this.freightView.setText("—");
        this.insuredFeeView.setText("—");
        this.totalView.setText("—");
        this.progress.setVisibility(View.GONE);
        this.quoteErrorView.setVisibility(View.GONE);
        this.refreshSubmitState();
    }

    private void showQuoteLoading() {
        this.freightView.setText("—");
        this.insuredFeeView.setText("—");
        this.totalView.setText(R.string.order_create_quoting);
        this.quoteErrorView.setVisibility(View.GONE);
        this.progress.setVisibility(View.VISIBLE);
        this.refreshSubmitState();
    }

    private void showQuoteError(AuthError error) {
        this.freightView.setText("—");
        this.insuredFeeView.setText("—");
        this.totalView.setText("—");
        this.progress.setVisibility(View.GONE);
        String message = this.describeQuoteError(error);
        this.quoteErrorView.setText(this.getString(
                R.string.order_create_quote_failed_retry, message));
        this.quoteErrorView.setOnClickListener(v -> {
            BigDecimal weight = this.readWeightOrNull();
            if (weight != null) {
                this.requestQuote(weight);
            }
        });
        this.quoteErrorView.setVisibility(View.VISIBLE);
        this.refreshSubmitState();
    }

    private void refreshSubmitState() {
        boolean ready = !this.quoteInFlight && !this.submitting && this.lastQuote != null;
        this.submitButton.setEnabled(ready);
        this.submitButton.setText(this.submitting
                ? R.string.order_create_submitting : R.string.order_create_submit);
    }

    private String describeQuoteError(AuthError error) {
        if (error == null) {
            return this.getString(R.string.order_create_error_generic, "");
        }
        switch (error.getCode()) {
            case "PRICE_RULE_MISSING":
                return this.getString(R.string.order_create_error_price_rule);
            case "INSURANCE_PRODUCT_MISSING":
                return this.getString(R.string.order_create_error_insurance);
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
            case "INSURANCE_PRODUCT_MISSING":
                return this.getString(R.string.order_create_error_insurance);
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

    @Override
    protected void onDestroy() {
        this.quoteHandler.removeCallbacksAndMessages(null);
        this.quoteRequestSeq++;
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * this.getResources().getDisplayMetrics().density);
    }

    private String contactOf(UserAddress address) {
        return address.getContactName() + "  " + address.getContactPhone();
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private static String money(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        return "¥" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
