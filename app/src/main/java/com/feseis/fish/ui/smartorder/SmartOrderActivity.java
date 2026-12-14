package com.feseis.fish.ui.smartorder;

import com.feseis.fish.R;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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
import com.feseis.fish.core.api.ApiResult;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.AiAddressDraft;
import com.feseis.fish.logistics.model.AiChatMessage;
import com.feseis.fish.logistics.model.AiOption;
import com.feseis.fish.logistics.model.AiOrderChatRequest;
import com.feseis.fish.logistics.model.AiOrderChatResponse;
import com.feseis.fish.logistics.model.AiOrderDraft;
import com.feseis.fish.logistics.model.AiQuote;
import com.feseis.fish.logistics.model.AiSelection;
import com.feseis.fish.logistics.model.Poi;
import com.feseis.fish.logistics.model.UserAddress;
import com.feseis.fish.logistics.store.ShipmentDraftStore;
import com.feseis.fish.ui.auth.LoginGate;
import com.feseis.fish.ui.order.OrderCreateActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 智能下单对话页：多轮补充信息，地址与类别通过后端接口校验，齐全后跳转确认下单。
 * 不做服务端会话：最近消息与草稿随每次请求携带。
 */
public class SmartOrderActivity extends AppCompatActivity {

    private static final int MAX_HISTORY = 12;

    private LogisticsApi api;
    private final List<AiChatMessage> history = new ArrayList<>();
    private AiOrderDraft draft;
    private AiQuote quote;
    private boolean ready;
    private boolean requesting;

    private ScrollView messageScroll;
    private LinearLayout messageContainer;
    private ScrollView optionsScroll;
    private LinearLayout optionsContainer;
    private TextView summaryView;
    private TextInputEditText input;
    private MaterialButton sendButton;
    private MaterialButton confirmButton;
    private CircularProgressIndicator progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_smart_order);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.smart_order_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (!SessionStore.get().isLoggedIn()) {
            LoginGate.start(this);
            this.finish();
            return;
        }
        this.api = LogisticsApiProvider.get(this);
        this.bindViews();
        this.appendBubble(this.getString(R.string.smart_order_greeting), false);
    }

    private void bindViews() {
        this.findViewById(R.id.tv_smart_order_back).setOnClickListener(v -> this.finish());
        this.messageScroll = this.findViewById(R.id.scroll_smart_order);
        this.messageContainer = this.findViewById(R.id.ll_smart_order_messages);
        this.optionsScroll = this.findViewById(R.id.scroll_smart_order_options);
        this.optionsContainer = this.findViewById(R.id.ll_smart_order_options);
        this.summaryView = this.findViewById(R.id.tv_smart_order_summary);
        this.input = this.findViewById(R.id.et_smart_order_input);
        this.sendButton = this.findViewById(R.id.btn_smart_order_send);
        this.confirmButton = this.findViewById(R.id.btn_smart_order_confirm);
        this.progress = this.findViewById(R.id.progress_smart_order);

        this.sendButton.setOnClickListener(v -> this.sendMessage());
        this.confirmButton.setOnClickListener(v -> this.goConfirm());
    }

    // ---------------------------------------------------------------- 发送

    private void sendMessage() {
        if (this.requesting) {
            return;
        }
        String content = this.input.getText() == null ? "" : this.input.getText().toString().trim();
        if (content.isEmpty()) {
            return;
        }
        if (content.length() > 500) {
            Toast.makeText(this, R.string.smart_order_too_long, Toast.LENGTH_SHORT).show();
            return;
        }
        this.input.setText("");
        this.appendBubble(content, true);
        this.history.add(AiChatMessage.user(content));
        this.requestChat(null);
    }

    private void chooseOption(AiOption option) {
        if (this.requesting || option == null) {
            return;
        }
        AiSelection selection;
        if ("category".equals(option.getField())) {
            if (option.getCategoryId() == null) {
                return;
            }
            selection = AiSelection.category(option.getCategoryId());
        } else {
            if (option.getPoiId() == null || option.getPoiId().isEmpty()) {
                return;
            }
            selection = AiSelection.poi(option.getField(), option.getPoiId());
        }
        String label = option.getLabel() == null || option.getLabel().isEmpty()
                ? this.getString(R.string.smart_order_confirm) : option.getLabel();
        // 仅展示，不进对话历史：避免模型把候选名误当成新的地址描述
        this.appendBubble(this.getString(R.string.smart_order_selected, label), true);
        this.optionsScroll.setVisibility(View.GONE);
        this.optionsContainer.removeAllViews();
        this.requestChat(selection);
    }

    private void requestChat(AiSelection selection) {
        this.requesting = true;
        this.progress.setVisibility(View.VISIBLE);
        this.sendButton.setEnabled(false);
        this.confirmButton.setEnabled(false);

        AiOrderChatRequest request = new AiOrderChatRequest(
                this.recentHistory(), this.draft, selection);
        this.api.aiOrderChat(request, result -> {
            if (this.isFinishing()) {
                return;
            }
            this.requesting = false;
            this.progress.setVisibility(View.GONE);
            this.sendButton.setEnabled(true);
            if (!result.isSuccess()) {
                Toast.makeText(this, this.errorText(result), Toast.LENGTH_LONG).show();
                this.updateConfirmState();
                return;
            }
            this.applyResponse(result.getData());
        });
    }

    private List<AiChatMessage> recentHistory() {
        int from = Math.max(0, this.history.size() - MAX_HISTORY);
        return new ArrayList<>(this.history.subList(from, this.history.size()));
    }

    private void applyResponse(AiOrderChatResponse response) {
        if (response == null) {
            return;
        }
        this.draft = response.getDraft();
        this.quote = response.getQuote();
        this.ready = response.isReady();

        String message = response.getAssistantMessage();
        if (message != null && !message.isEmpty()) {
            this.appendBubble(message, false);
            this.history.add(AiChatMessage.assistant(message));
        }
        this.renderOptions(response.getOptions());
        this.renderSummary();
        this.updateConfirmState();
    }

    private void updateConfirmState() {
        boolean visible = this.ready && !this.requesting;
        this.confirmButton.setVisibility(visible ? View.VISIBLE : View.GONE);
        this.confirmButton.setEnabled(visible);
    }

    private String errorText(ApiResult<AiOrderChatResponse> result) {
        AuthError error = result.getError();
        String message = error == null || error.getMessage() == null ? "" : error.getMessage();
        if (message.isEmpty()) {
            message = this.getString(R.string.smart_order_error_unknown);
        }
        return this.getString(R.string.smart_order_error, message);
    }

    // ---------------------------------------------------------------- 展示

    private void appendBubble(String text, boolean user) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(15f);
        bubble.setTextColor(ContextCompat.getColor(this,
                user ? R.color.white : R.color.fish_text_primary));
        bubble.setBackgroundResource(user
                ? R.drawable.bg_chat_user : R.drawable.bg_chat_assistant);
        bubble.setLineSpacing(this.dp(2), 1f);
        bubble.setPadding(this.dp(14), this.dp(10), this.dp(14), this.dp(10));
        bubble.setMaxWidth((int) (this.getResources().getDisplayMetrics().widthPixels * 0.82f));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = user ? Gravity.END : Gravity.START;
        params.topMargin = this.dp(8);
        this.messageContainer.addView(bubble, params);
        this.messageScroll.post(() -> this.messageScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void renderOptions(List<AiOption> options) {
        this.optionsContainer.removeAllViews();
        if (options == null || options.isEmpty()) {
            this.optionsScroll.setVisibility(View.GONE);
            return;
        }
        for (AiOption option : options) {
            MaterialButton button = new MaterialButton(this);
            button.setAllCaps(false);
            button.setText(this.optionText(option));
            button.setTextSize(14f);
            button.setTextColor(ContextCompat.getColor(this, R.color.fish_text_primary));
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.white)));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.fish_card_stroke)));
            button.setStrokeWidth(this.dp(1));
            button.setCornerRadius(this.dp(10));
            button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            button.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            button.setSingleLine(false);
            button.setMaxLines(4);
            button.setPadding(this.dp(12), this.dp(10), this.dp(12), this.dp(10));
            button.setOnClickListener(v -> this.chooseOption(option));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = this.dp(8);
            this.optionsContainer.addView(button, params);
        }
        this.optionsScroll.setVisibility(View.VISIBLE);
        this.capOptionsHeight();
    }

    private String optionText(AiOption option) {
        String label = option.getLabel() == null ? "" : option.getLabel();
        String address = option.getAddress() == null ? "" : option.getAddress();
        if (address.isEmpty() || address.equals(label)) {
            return label;
        }
        return label + "\n" + address;
    }

    /** 候选多时限制选项区高度，避免把对话区完全挤掉。 */
    private void capOptionsHeight() {
        this.optionsScroll.post(() -> {
            int max = this.dp(200);
            ViewGroup.LayoutParams params = this.optionsScroll.getLayoutParams();
            params.height = this.optionsContainer.getHeight() > max
                    ? max : ViewGroup.LayoutParams.WRAP_CONTENT;
            this.optionsScroll.setLayoutParams(params);
        });
    }

    private void renderSummary() {
        if (this.draft == null) {
            this.summaryView.setVisibility(View.GONE);
            return;
        }
        List<String> lines = new ArrayList<>();
        this.addPartyLine(lines, R.string.smart_order_summary_sender, this.draft.getSender());
        this.addPartyLine(lines, R.string.smart_order_summary_receiver, this.draft.getReceiver());

        StringBuilder item = new StringBuilder();
        this.appendPart(item, this.draft.getItemName());
        this.appendPart(item, this.draft.getCategoryName());
        if (this.draft.getWeightKg() != null) {
            this.appendPart(item, this.weightText(this.draft.getWeightKg()) + " kg");
        }
        if (item.length() > 0) {
            lines.add(this.getString(R.string.smart_order_summary_item, item));
        }
        if (this.quote != null) {
            lines.add(this.getString(R.string.smart_order_summary_freight,
                    "¥" + this.quote.getFreightAmount()
                            .setScale(2, RoundingMode.HALF_UP).toPlainString()));
        }
        if (lines.isEmpty()) {
            this.summaryView.setVisibility(View.GONE);
            return;
        }
        this.summaryView.setText(TextUtils.join("\n", lines));
        this.summaryView.setVisibility(View.VISIBLE);
    }

    private void addPartyLine(List<String> lines, int labelRes, AiAddressDraft address) {
        if (address == null) {
            return;
        }
        String name = trim(address.getContactName());
        String phone = trim(address.getContactPhone());
        String text = trim(address.getAddressText());
        if (text.isEmpty() && address.getPoi() != null) {
            text = address.getPoi().summary();
        }
        String head = (name + " " + phone).trim();
        String content = head;
        if (!text.isEmpty()) {
            content = content.isEmpty() ? text : content + " · " + text;
        }
        if (!content.isEmpty()) {
            lines.add(this.getString(labelRes, content));
        }
    }

    private void appendPart(StringBuilder builder, String part) {
        if (part == null || part.trim().isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(" · ");
        }
        builder.append(part.trim());
    }

    // ---------------------------------------------------------------- 确认下单

    private void goConfirm() {
        if (!this.ready || this.draft == null) {
            Toast.makeText(this, R.string.smart_order_confirm_incomplete, Toast.LENGTH_SHORT).show();
            return;
        }
        UserAddress sender = toUserAddress(this.draft.getSender());
        UserAddress receiver = toUserAddress(this.draft.getReceiver());
        if (sender == null || receiver == null) {
            Toast.makeText(this, R.string.smart_order_confirm_incomplete, Toast.LENGTH_SHORT).show();
            return;
        }
        ShipmentDraftStore.get().setSender(sender);
        ShipmentDraftStore.get().setReceiver(receiver);

        Intent intent = new Intent(this, OrderCreateActivity.class);
        intent.putExtra(OrderCreateActivity.EXTRA_AI_PREFILL, true);
        intent.putExtra(OrderCreateActivity.EXTRA_AI_ITEM_NAME, this.draft.getItemName());
        intent.putExtra(OrderCreateActivity.EXTRA_AI_REMARK, this.draft.getRemark());
        if (this.draft.getCategoryId() != null) {
            intent.putExtra(OrderCreateActivity.EXTRA_AI_CATEGORY_ID,
                    this.draft.getCategoryId().intValue());
        }
        if (this.draft.getWeightKg() != null) {
            intent.putExtra(OrderCreateActivity.EXTRA_AI_WEIGHT,
                    this.draft.getWeightKg().doubleValue());
        }
        this.startActivity(intent);
    }

    private static UserAddress toUserAddress(AiAddressDraft address) {
        if (address == null || address.getPoi() == null) {
            return null;
        }
        Poi poi = address.getPoi();
        return new UserAddress("", poi.getPoiId(), poi.getPoiName(), poi.getAdcode(),
                poi.getProvince(), poi.getCity(), poi.getDistrict(), poi.getLng(), poi.getLat(),
                trim(address.getContactName()), trim(address.getContactPhone()),
                poi.getAddress(), "", "");
    }

    // ---------------------------------------------------------------- 工具

    private int dp(int value) {
        return Math.round(value * this.getResources().getDisplayMetrics().density);
    }

    private String weightText(double weight) {
        return BigDecimal.valueOf(weight).stripTrailingZeros().toPlainString();
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
