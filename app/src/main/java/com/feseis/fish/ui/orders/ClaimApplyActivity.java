package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.concurrent.AppExecutors;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.ui.auth.LoginGate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 理赔申请：选择类型、填写索赔金额与说明、上传价值证明。
 */
public class ClaimApplyActivity extends AppCompatActivity {

    private static final String EXTRA_WAYBILL_ID = "extra_waybill_id";
    private static final String EXTRA_BASE_LIABILITY = "extra_base_liability";
    private static final String EXTRA_WAYBILL_NO = "extra_waybill_no";
    private static final String EXTRA_CLAIM_LIMIT = "extra_claim_limit";
    private static final Pattern MONEY_PATTERN = Pattern.compile("^\\d{1,8}(\\.\\d{1,2})?$");
    private static final int MAX_PHOTOS = 3;
    private static final int MAX_PHOTO_BYTES = 3 * 1024 * 1024;

    private LogisticsApi api;
    private String waybillId;
    private String waybillNo;
    private BigDecimal claimLimit;
    private boolean baseLiability;
    private TextView typeLabel;
    private TextView baseHint;
    private ChipGroup typeGroup;
    private TextView quickReasonLabel;
    private ChipGroup quickReasonGroup;
    private TextInputLayout lossLayout;
    private TextInputEditText lossInput;
    private TextInputLayout reasonLayout;
    private TextInputEditText reasonInput;
    private MaterialButton submitButton;
    private TextView photoHint;
    private CircularProgressIndicator progress;
    private final List<String> evidencePhotos = new ArrayList<>();
    private ActivityResultLauncher<String> photoPicker;
    private int claimType = 1;
    private boolean submitting;

    public static Intent newIntent(Context context, String waybillId) {
        return newIntent(context, waybillId, false, "", null);
    }

    /** baseLiability 为 true 时按基础承运责任受理，仅允许丢失类型。 */
    public static Intent newIntent(Context context, String waybillId, boolean baseLiability) {
        return newIntent(context, waybillId, baseLiability, "", null);
    }

    public static Intent newIntent(Context context, String waybillId, boolean baseLiability,
                                   String waybillNo, BigDecimal claimLimit) {
        Intent intent = new Intent(context, ClaimApplyActivity.class);
        intent.putExtra(EXTRA_WAYBILL_ID, waybillId);
        intent.putExtra(EXTRA_BASE_LIABILITY, baseLiability);
        intent.putExtra(EXTRA_WAYBILL_NO, waybillNo == null ? "" : waybillNo);
        if (claimLimit != null) {
            intent.putExtra(EXTRA_CLAIM_LIMIT, claimLimit.toPlainString());
        }
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_claim_apply);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.claim_apply_root),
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
        this.waybillId = this.getIntent().getStringExtra(EXTRA_WAYBILL_ID);
        this.waybillNo = this.getIntent().getStringExtra(EXTRA_WAYBILL_NO);
        this.baseLiability = this.getIntent().getBooleanExtra(EXTRA_BASE_LIABILITY, false);
        String limit = this.getIntent().getStringExtra(EXTRA_CLAIM_LIMIT);
        if (limit != null && !limit.isEmpty()) {
            try {
                this.claimLimit = new BigDecimal(limit);
            } catch (NumberFormatException e) {
                this.claimLimit = null;
            }
        }
        this.photoPicker = this.registerForActivityResult(
                new ActivityResultContracts.GetContent(), this::onPhotoPicked);
        this.bindViews();
        this.renderTypes();
        this.renderPhotoHint();
    }

    private void bindViews() {
        this.findViewById(R.id.tv_claim_apply_back).setOnClickListener(v -> this.finish());
        this.typeLabel = this.findViewById(R.id.tv_claim_type_label);
        this.baseHint = this.findViewById(R.id.tv_claim_base_hint);
        this.typeGroup = this.findViewById(R.id.cg_claim_type);
        this.lossLayout = this.findViewById(R.id.til_claim_loss);
        this.lossInput = this.findViewById(R.id.et_claim_loss);
        this.reasonLayout = this.findViewById(R.id.til_claim_reason);
        this.reasonInput = this.findViewById(R.id.et_claim_reason);
        this.quickReasonLabel = this.findViewById(R.id.tv_claim_quick_label);
        this.quickReasonGroup = this.findViewById(R.id.cg_claim_quick_reasons);
        this.reasonInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s != null && s.toString().trim().length() > 0) {
                    ClaimApplyActivity.this.reasonLayout.setError(null);
                }
            }
        });
        this.submitButton = this.findViewById(R.id.btn_claim_submit);
        this.photoHint = this.findViewById(R.id.tv_claim_photo_hint);
        this.progress = this.findViewById(R.id.progress_claim_submit);
        this.submitButton.setOnClickListener(v -> this.submit());
        this.findViewById(R.id.btn_claim_photo).setOnClickListener(v -> {
            if (this.evidencePhotos.size() >= MAX_PHOTOS) {
                Toast.makeText(this, R.string.claim_photo_max, Toast.LENGTH_SHORT).show();
                return;
            }
            this.photoPicker.launch("image/*");
        });
        this.typeGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            View chip = group.findViewById(checkedIds.get(0));
            if (chip != null && chip.getTag() instanceof Integer) {
                this.claimType = (Integer) chip.getTag();
                this.renderQuickReasons();
                this.renderReasonHelper();
            }
        });
    }

    private void renderTypes() {
        this.baseHint.setVisibility(View.VISIBLE);
        this.baseHint.setText(this.summaryText());
        this.lossLayout.setHelperText(this.getString(R.string.claim_loss_helper));
        if (this.baseLiability) {
            this.typeLabel.setVisibility(View.GONE);
            this.typeGroup.setVisibility(View.GONE);
            this.claimType = 1;
            this.renderQuickReasons();
            this.renderReasonHelper();
            return;
        }
        String[] labels = {
                this.getString(R.string.claim_type_lost),
                this.getString(R.string.claim_type_broken),
                this.getString(R.string.claim_type_short)
        };
        for (int i = 0; i < labels.length; i++) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setTag(i + 1);
            this.typeGroup.addView(chip);
        }
        Chip first = (Chip) this.typeGroup.getChildAt(0);
        first.setChecked(true);
        this.claimType = 1;
        this.renderQuickReasons();
        this.renderReasonHelper();
    }

    /** 按理赔类型展示可一键追加的常用描述，降低空白输入框的填写门槛。 */
    private void renderQuickReasons() {
        if (this.quickReasonGroup == null) {
            return;
        }
        this.quickReasonGroup.removeAllViews();
        int[] labels = this.claimType == 2
                ? new int[]{R.string.claim_quick_broken_package,
                R.string.claim_quick_broken_item, R.string.claim_quick_broken_use}
                : this.claimType == 3
                ? new int[]{R.string.claim_quick_short_count,
                R.string.claim_quick_short_missing}
                : new int[]{R.string.claim_quick_lost_trace,
                R.string.claim_quick_lost_confirmed, R.string.claim_quick_lost_all};
        for (int label : labels) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(label);
            chip.setCheckable(false);
            chip.setClickable(true);
            chip.setOnClickListener(v -> this.appendReason(this.getString(label)));
            this.quickReasonGroup.addView(chip);
        }
        this.quickReasonLabel.setVisibility(View.VISIBLE);
        this.quickReasonGroup.setVisibility(View.VISIBLE);
    }

    /** 按理赔类型切换输入框下方的填写示例。 */
    private void renderReasonHelper() {
        int helper = this.claimType == 2 ? R.string.claim_reason_helper_broken
                : this.claimType == 3 ? R.string.claim_reason_helper_short
                : R.string.claim_reason_helper_lost;
        this.reasonLayout.setHelperText(this.getString(helper));
    }

    /** 快捷描述追加到说明末尾，已在文本中则不重复追加。 */
    private void appendReason(String phrase) {
        String current = this.reasonInput.getText() == null
                ? "" : this.reasonInput.getText().toString().trim();
        if (current.contains(phrase)) {
            return;
        }
        String next = current.isEmpty() ? phrase : current + "；" + phrase;
        this.reasonInput.setText(next);
        this.reasonInput.setSelection(next.length());
        this.reasonLayout.setError(null);
    }

    private String summaryText() {
        String no = this.waybillNo == null || this.waybillNo.isEmpty() ? "—" : this.waybillNo;
        if (this.baseLiability) {
            return this.getString(R.string.claim_apply_base_summary, no);
        }
        if (this.claimLimit != null) {
            return this.getString(R.string.claim_apply_insured_summary, no, this.limitText());
        }
        return this.getString(R.string.claim_apply_summary_no_limit, no);
    }

    private String limitText() {
        return this.claimLimit == null ? null
                : this.claimLimit.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private void submit() {
        if (this.submitting) {
            return;
        }
        this.lossLayout.setError(null);
        this.reasonLayout.setError(null);
        String rawLoss = this.lossInput.getText() == null
                ? "" : this.lossInput.getText().toString().trim();
        if (!MONEY_PATTERN.matcher(rawLoss).matches()
                || new BigDecimal(rawLoss).signum() <= 0) {
            this.lossLayout.setError(this.getString(R.string.claim_error_loss));
            return;
        }
        String reason = this.reasonInput.getText() == null
                ? "" : this.reasonInput.getText().toString().trim();
        if (reason.isEmpty()) {
            this.reasonLayout.setError(this.getString(R.string.claim_error_reason));
            return;
        }
        if (this.evidencePhotos.isEmpty()) {
            Toast.makeText(this, R.string.claim_error_evidence, Toast.LENGTH_SHORT).show();
            return;
        }

        String typeText = this.claimType == 1 ? this.getString(R.string.claim_type_lost)
                : this.claimType == 2 ? this.getString(R.string.claim_type_broken)
                : this.getString(R.string.claim_type_short);
        String no = this.waybillNo == null || this.waybillNo.isEmpty() ? "—" : this.waybillNo;
        this.submitButton.setEnabled(false);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.claim_confirm_title)
                .setMessage(this.getString(R.string.claim_confirm_message,
                        no, typeText, rawLoss, this.evidencePhotos.size()))
                .setNegativeButton(R.string.address_cancel,
                        (dialog, which) -> this.submitButton.setEnabled(true))
                .setOnCancelListener(dialog -> this.submitButton.setEnabled(true))
                .setPositiveButton(R.string.claim_confirm_submit,
                        (dialog, which) -> this.send(rawLoss, reason))
                .show();
    }

    private void send(String rawLoss, String reason) {
        this.submitting = true;
        this.submitButton.setEnabled(false);
        this.progress.setVisibility(View.VISIBLE);
        this.api.createClaim(this.waybillId, this.claimType, new BigDecimal(rawLoss).doubleValue(),
                reason, this.evidencePhotos, result -> {
                    this.submitting = false;
                    this.submitButton.setEnabled(true);
                    this.progress.setVisibility(View.GONE);
                    if (!result.isSuccess()) {
                        String message = result.getError() == null
                                ? "" : result.getError().getMessage();
                        Toast.makeText(this,
                                this.getString(R.string.claim_error_generic, message),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    Toast.makeText(this, R.string.claim_success, Toast.LENGTH_SHORT).show();
                    this.finish();
                });
    }

    private void onPhotoPicked(@Nullable Uri uri) {
        if (uri == null) {
            return;
        }
        AppExecutors.io(() -> {
            byte[] bytes;
            try (InputStream input = this.getContentResolver().openInputStream(uri)) {
                if (input == null) {
                    throw new IOException("open failed");
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                    if (output.size() > MAX_PHOTO_BYTES) {
                        AppExecutors.main(() -> {
                            if (this.isFinishing() || this.isDestroyed()) {
                                return;
                            }
                            Toast.makeText(this, R.string.claim_photo_too_large,
                                    Toast.LENGTH_SHORT).show();
                        });
                        return;
                    }
                }
                bytes = output.toByteArray();
            } catch (IOException e) {
                AppExecutors.main(() -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    Toast.makeText(this, R.string.claim_photo_failed, Toast.LENGTH_SHORT).show();
                });
                return;
            }
            if (bytes.length == 0) {
                return;
            }
            String encoded = Base64.encodeToString(bytes, Base64.NO_WRAP);
            AppExecutors.main(() -> {
                if (this.isFinishing() || this.isDestroyed()) {
                    return;
                }
                this.evidencePhotos.add(encoded);
                this.renderPhotoHint();
            });
        });
    }

    private void renderPhotoHint() {
        this.photoHint.setText(this.getString(R.string.claim_photo_hint,
                this.evidencePhotos.size(), MAX_PHOTOS));
    }
}
