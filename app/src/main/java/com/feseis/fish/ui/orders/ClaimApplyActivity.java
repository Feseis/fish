package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 理赔申请：选择类型、填写损失金额与说明。
 */
public class ClaimApplyActivity extends AppCompatActivity {

    private static final String EXTRA_WAYBILL_ID = "extra_waybill_id";
    private static final Pattern MONEY_PATTERN = Pattern.compile("^\\d{1,8}(\\.\\d{1,2})?$");
    private static final int MAX_PHOTOS = 3;
    private static final int MAX_PHOTO_BYTES = 3 * 1024 * 1024;

    private LogisticsApi api;
    private String waybillId;
    private ChipGroup typeGroup;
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
        Intent intent = new Intent(context, ClaimApplyActivity.class);
        intent.putExtra(EXTRA_WAYBILL_ID, waybillId);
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
        this.photoPicker = this.registerForActivityResult(
                new ActivityResultContracts.GetContent(), this::onPhotoPicked);
        this.bindViews();
        this.renderTypes();
        this.renderPhotoHint();
    }

    private void bindViews() {
        this.findViewById(R.id.tv_claim_apply_back).setOnClickListener(v -> this.finish());
        this.typeGroup = this.findViewById(R.id.cg_claim_type);
        this.lossLayout = this.findViewById(R.id.til_claim_loss);
        this.lossInput = this.findViewById(R.id.et_claim_loss);
        this.reasonLayout = this.findViewById(R.id.til_claim_reason);
        this.reasonInput = this.findViewById(R.id.et_claim_reason);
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
            }
        });
    }

    private void renderTypes() {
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
