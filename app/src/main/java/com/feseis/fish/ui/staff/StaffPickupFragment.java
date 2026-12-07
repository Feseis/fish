package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.concurrent.AppExecutors;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.DeliveryTaskApi;
import com.feseis.fish.logistics.api.DeliveryTaskApiProvider;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.BatchPickupResult;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillAddress;
import com.feseis.fish.logistics.model.WorkSummary;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 物流工作台：待揽收与待派送切换；点击待揽收卡片打开核验弹窗。
 */
public class StaffPickupFragment extends Fragment {

    private static final int PAGE_SIZE = 20;
    private static final long SEARCH_DEBOUNCE_MS = 300L;
    private static final int PHOTO_MAX_EDGE = 1280;
    private static final int PHOTO_QUALITY = 75;
    /** 身份证信息核验 Mock 的固定耗时。 */
    private static final long PHOTO_CHECK_DELAY_MS = 1000L;
    private static final int BATCH_TAP_COUNT = 5;
    private static final long BATCH_TAP_WINDOW_MS = 2000L;

    private LogisticsApi api;
    private DeliveryTaskApi deliveryTaskApi;
    private StaffPickupAdapter adapter;
    private StaffDeliveryTaskAdapter deliveryTaskAdapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private View loadingView;
    private View errorView;
    private TextView errorTextView;
    private View errorBannerView;
    private TextView errorBannerTextView;
    private TextView searchScopeView;
    private SwipeRefreshLayout swipeRefresh;
    private EditText searchInput;
    private String searchQuery = "";
    /** -1 表示摘要尚未加载，模式按钮显示“—”，不展示假 0。 */
    private int pickupCount = -1;
    private int deliveryCount = -1;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;
    private boolean deliveryMode;
    private boolean deliveryLoading;
    private String accountId = "";
    private ImageView pickupPhotoView;
    private TextView pickupPhotoEmptyView;
    private Button pickupPhotoButton;
    private MaterialCardView pickupPhotoCard;
    private View pickupPhotoCheckLayer;
    private View pickupPhotoCheckProgress;
    private TextView pickupPhotoCheckText;
    private View pickupPhotoVerifiedView;
    private boolean pickupPhotoVerified;
    private AlertDialog verifyDialog;
    private Runnable pickupPhotoCheckRunnable;
    private int pickupTabTapCount;
    private long pickupTabFirstTapAt;
    private boolean batchPickupRunning;
    private AlertDialog batchPickupDialog;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = this::applyServerSearch;
    private String pickupPhotoBase64 = "";
    private File pendingPhotoFile;

    private final StaffPickupAdapter.Listener pickupListener = this::showVerifyDialog;

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), this::onPhotoTaken);

    private final StaffDeliveryTaskAdapter.Listener deliveryTaskListener = task ->
            this.startActivity(StaffDeliveryTaskActivity.newIntent(
                    requireContext(), task.getDeliveryTaskId()));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_staff_pickup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LoginResult session = SessionStore.get().getSession();
        this.accountId = session == null ? "" : session.getAccountId();
        this.api = LogisticsApiProvider.get(requireContext());
        this.deliveryTaskApi = DeliveryTaskApiProvider.get(requireContext());
        this.recyclerView = view.findViewById(R.id.rv_staff_pickup);
        this.emptyView = view.findViewById(R.id.empty_staff_pickup);
        this.loadingView = view.findViewById(R.id.layout_staff_loading);
        this.errorView = view.findViewById(R.id.layout_staff_error);
        this.errorTextView = view.findViewById(R.id.tv_staff_error);
        this.errorBannerView = view.findViewById(R.id.layout_staff_error_banner);
        this.errorBannerTextView = view.findViewById(R.id.tv_staff_error_banner);
        this.searchScopeView = view.findViewById(R.id.tv_staff_search_scope);
        view.findViewById(R.id.btn_staff_retry).setOnClickListener(v -> this.loadCurrentMode());
        view.findViewById(R.id.btn_staff_error_banner_retry)
                .setOnClickListener(v -> this.loadCurrentMode());
        this.adapter = new StaffPickupAdapter(this.pickupListener);
        this.deliveryTaskAdapter = new StaffDeliveryTaskAdapter(this.deliveryTaskListener);
        this.swipeRefresh = view.findViewById(R.id.swipe_staff);
        this.swipeRefresh.setOnRefreshListener(this::loadCurrentMode);
        this.searchInput = view.findViewById(R.id.et_staff_search);
        this.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                StaffPickupFragment.this.onSearchChanged(s == null ? "" : s.toString());
            }
        });
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        this.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (StaffPickupFragment.this.deliveryMode) {
                    return;
                }
                LinearLayoutManager manager = (LinearLayoutManager) rv.getLayoutManager();
                if (manager != null && manager.findLastVisibleItemPosition()
                        >= StaffPickupFragment.this.adapter.size() - 3) {
                    StaffPickupFragment.this.loadNextPage();
                }
            }
        });
        MaterialButtonToggleGroup toggle = view.findViewById(R.id.toggle_staff_mode);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            this.deliveryMode = checkedId == R.id.btn_mode_delivery;
            this.applyMode();
        });
        View pickupTab = view.findViewById(R.id.btn_mode_pickup);
        pickupTab.setOnClickListener(v -> this.onPickupTabTapped());
        this.applyMode(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        this.loadWorkSummary();
        this.loadCurrentMode();
    }

    @Override
    public void onDestroyView() {
        this.mainHandler.removeCallbacks(this.searchRunnable);
        this.cancelPhotoCheckMock();
        this.dismissBatchPickupDialog();
        super.onDestroyView();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            this.loadWorkSummary();
            this.loadCurrentMode();
        }
    }

    private void loadCurrentMode() {
        if (this.deliveryMode) {
            this.loadDelivery();
        } else {
            this.loadFirstPage();
        }
    }

    private void applyMode() {
        this.applyMode(true);
    }

    private void applyMode(boolean load) {
        if (this.recyclerView == null) {
            return;
        }
        View view = this.getView();
        if (view != null) {
            TextView emptyText = view.findViewById(R.id.tv_staff_empty);
            emptyText.setText(this.deliveryMode
                    ? R.string.staff_delivery_empty
                    : R.string.staff_pickup_empty);
        }
        if (load) {
            // 切换模式后旧列表不属于当前模式，清空后按四态重新加载。
            if (this.deliveryMode) {
                this.deliveryTaskAdapter.submit(null);
            } else {
                this.adapter.submit(null);
            }
        }
        this.recyclerView.setAdapter(this.deliveryMode ? this.deliveryTaskAdapter : this.adapter);
        if (this.deliveryMode) {
            this.adapter.filter(this.searchQuery);
            this.deliveryTaskAdapter.filter(this.searchQuery);
        } else {
            // 待揽收由服务端 keyword 过滤，本地不再二次过滤。
            this.adapter.filter("");
            this.deliveryTaskAdapter.filter("");
        }
        this.updateModeLabels();
        if (load) {
            this.showLoadingState();
            this.loadWorkSummary();
            this.loadCurrentMode();
        } else {
            this.showLoadingState();
        }
    }

    /** 切号后旧页面不得再用新会话请求员工接口。 */
    private boolean isSameAccount() {
        LoginResult session = SessionStore.get().getSession();
        return session != null && !this.accountId.isEmpty()
                && this.accountId.equals(session.getAccountId());
    }

    /** 待揽收按钮 2 秒内 5 连击触发一键揽收。 */
    private void onPickupTabTapped() {
        long now = SystemClock.elapsedRealtime();
        if (this.pickupTabTapCount == 0
                || now - this.pickupTabFirstTapAt > BATCH_TAP_WINDOW_MS) {
            this.pickupTabFirstTapAt = now;
            this.pickupTabTapCount = 1;
            return;
        }
        this.pickupTabTapCount++;
        if (this.pickupTabTapCount < BATCH_TAP_COUNT) {
            return;
        }
        this.pickupTabTapCount = 0;
        this.confirmBatchPickup();
    }

    private void confirmBatchPickup() {
        if (this.batchPickupRunning || !this.isAdded() || !this.isSameAccount()) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_batch_pickup_title)
                .setMessage(R.string.staff_batch_pickup_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_batch_pickup_confirm,
                        (dialog, which) -> this.batchPickupAll())
                .show();
    }

    private void batchPickupAll() {
        if (this.batchPickupRunning || this.api == null) {
            return;
        }
        this.batchPickupRunning = true;
        this.batchPickupDialog = new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.staff_batch_pickup_running)
                .setCancelable(false)
                .show();
        this.api.pickupAll(result -> {
            this.dismissBatchPickupDialog();
            this.batchPickupRunning = false;
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_batch_pickup_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            BatchPickupResult data = result.getData();
            int picked = data == null ? 0 : data.getPickedCount();
            int failed = data == null ? 0 : data.getFailedCount();
            if (picked == 0 && failed == 0) {
                Toast.makeText(requireContext(), R.string.staff_batch_pickup_empty,
                        Toast.LENGTH_SHORT).show();
            } else if (failed > 0) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_batch_pickup_partial, picked, failed),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_batch_pickup_success, picked),
                        Toast.LENGTH_SHORT).show();
            }
            this.loadFirstPage();
            this.loadWorkSummary();
        });
    }

    private void dismissBatchPickupDialog() {
        if (this.batchPickupDialog != null && this.batchPickupDialog.isShowing()) {
            this.batchPickupDialog.dismiss();
        }
        this.batchPickupDialog = null;
    }

    private void showVerifyDialog(Waybill waybill) {
        View content = this.getLayoutInflater().inflate(R.layout.dialog_pickup_verify, null);
        TextView waybillView = content.findViewById(R.id.tv_pickup_verify_waybill);
        waybillView.setText(getString(R.string.staff_pickup_waybill_no, waybill.getWaybillNo()));
        TextView senderView = content.findViewById(R.id.tv_pickup_verify_sender);
        TextView addressView = content.findViewById(R.id.tv_pickup_verify_address);
        WaybillAddress sender = waybill.getSender();
        if (sender == null) {
            senderView.setText(R.string.staff_pickup_verify_sender_unknown);
            addressView.setText("");
        } else {
            senderView.setText(getString(R.string.staff_pickup_verify_sender,
                    sender.getName(), sender.getPhone()));
            addressView.setText(sender.fullAddress());
        }
        this.pickupPhotoView = content.findViewById(R.id.iv_pickup_photo);
        this.pickupPhotoEmptyView = content.findViewById(R.id.tv_pickup_photo_empty);
        this.pickupPhotoButton = content.findViewById(R.id.btn_pickup_photo);
        this.pickupPhotoCard = content.findViewById(R.id.card_pickup_photo);
        this.pickupPhotoCheckLayer = content.findViewById(R.id.layout_pickup_photo_check);
        this.pickupPhotoCheckProgress = content.findViewById(R.id.progress_pickup_photo_check);
        this.pickupPhotoCheckText = content.findViewById(R.id.tv_pickup_photo_check);
        this.pickupPhotoVerifiedView = content.findViewById(R.id.tv_pickup_photo_verified);
        this.pickupPhotoVerified = false;
        this.pickupPhotoBase64 = "";
        this.pickupPhotoButton.setOnClickListener(v -> this.takePickupPhoto());

        TextInputEditText codeInput = content.findViewById(R.id.et_pickup_code);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_pickup_verify_title)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_pickup_verify_confirm, null)
                .create();
        this.verifyDialog = dialog;
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> this.verify(waybill, codeInput, dialog)));
        dialog.setOnDismissListener(d -> this.resetPickupPhoto());
        dialog.show();
    }

    private void verify(Waybill waybill, TextInputEditText codeInput, AlertDialog dialog) {
        String pickupCode = codeInput.getText() == null
                ? "" : codeInput.getText().toString().trim();
        if (!pickupCode.matches("\\d{6}")) {
            Toast.makeText(requireContext(), R.string.staff_pickup_verify_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String photoBase64 = this.pickupPhotoBase64;
        if (photoBase64 == null || photoBase64.isEmpty()) {
            Toast.makeText(requireContext(), R.string.staff_pickup_photo_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (!this.pickupPhotoVerified) {
            Toast.makeText(requireContext(), R.string.staff_pickup_photo_check_wait,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Button confirmButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        confirmButton.setEnabled(false);
        this.api.verifyPickup(waybill.getWaybillId(), pickupCode, photoBase64, result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                dialog.dismiss();
                Toast.makeText(requireContext(), R.string.staff_pickup_success,
                        Toast.LENGTH_SHORT).show();
                this.loadFirstPage();
                this.loadWorkSummary();
                return;
            }
            if (dialog.isShowing()) {
                confirmButton.setEnabled(true);
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_pickup_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
    }

    /** 启动系统相机，结果写入缓存目录，避免申请存储权限。 */
    private void takePickupPhoto() {
        this.deletePendingPhoto();
        File dir = new File(requireContext().getCacheDir(), "pickup_photos");
        if (!dir.exists() && !dir.mkdirs()) {
            Toast.makeText(requireContext(), R.string.staff_pickup_photo_failed,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        this.pendingPhotoFile = new File(dir, "pickup_" + System.currentTimeMillis() + ".jpg");
        Uri uri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", this.pendingPhotoFile);
        try {
            this.takePictureLauncher.launch(uri);
        } catch (ActivityNotFoundException e) {
            this.deletePendingPhoto();
            Toast.makeText(requireContext(), R.string.staff_pickup_photo_no_camera,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void onPhotoTaken(Boolean success) {
        File file = this.pendingPhotoFile;
        if (!Boolean.TRUE.equals(success) || file == null || !file.exists()) {
            this.deletePendingPhoto();
            return;
        }
        if (!this.isAdded()) {
            this.deletePendingPhoto();
            return;
        }
        AppExecutors.io(() -> {
            Bitmap bitmap = decodePickupPhoto(file);
            String base64 = "";
            if (bitmap != null) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, PHOTO_QUALITY, out);
                base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            }
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            Bitmap resultBitmap = bitmap;
            String resultBase64 = base64;
            AppExecutors.main(() -> this.applyPickupPhoto(resultBitmap, resultBase64));
        });
    }

    private void applyPickupPhoto(Bitmap bitmap, String base64) {
        if (!this.isAdded()) {
            return;
        }
        this.pendingPhotoFile = null;
        if (bitmap == null) {
            Toast.makeText(requireContext(), R.string.staff_pickup_photo_failed,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        this.pickupPhotoBase64 = base64;
        if (this.pickupPhotoView != null) {
            this.pickupPhotoView.setImageBitmap(bitmap);
            this.pickupPhotoView.setVisibility(View.VISIBLE);
        }
        if (this.pickupPhotoEmptyView != null) {
            this.pickupPhotoEmptyView.setVisibility(View.GONE);
        }
        if (this.pickupPhotoButton != null) {
            this.pickupPhotoButton.setText(R.string.staff_pickup_photo_retake);
        }
        this.startPhotoCheckMock();
    }

    /** 身份证信息核验 Mock：固定 1 秒后置为已核验，不调用任何接口。 */
    private void startPhotoCheckMock() {
        this.cancelPhotoCheckMock();
        this.pickupPhotoVerified = false;
        if (this.pickupPhotoCard != null) {
            this.pickupPhotoCard.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.fish_card_stroke));
        }
        if (this.pickupPhotoVerifiedView != null) {
            this.pickupPhotoVerifiedView.setVisibility(View.GONE);
        }
        if (this.pickupPhotoCheckLayer != null) {
            this.pickupPhotoCheckLayer.setVisibility(View.VISIBLE);
        }
        if (this.pickupPhotoCheckProgress != null) {
            this.pickupPhotoCheckProgress.setVisibility(View.VISIBLE);
        }
        if (this.pickupPhotoCheckText != null) {
            this.pickupPhotoCheckText.setText(R.string.staff_pickup_photo_checking);
        }
        this.setVerifyEnabled(false);
        this.pickupPhotoCheckRunnable = () -> {
            this.pickupPhotoCheckRunnable = null;
            if (!this.isAdded()) {
                return;
            }
            this.pickupPhotoVerified = true;
            if (this.pickupPhotoCheckLayer != null) {
                this.pickupPhotoCheckLayer.setVisibility(View.GONE);
            }
            if (this.pickupPhotoVerifiedView != null) {
                this.pickupPhotoVerifiedView.setVisibility(View.VISIBLE);
            }
            if (this.pickupPhotoCard != null) {
                this.pickupPhotoCard.setStrokeColor(
                        ContextCompat.getColor(requireContext(), R.color.fish_success));
            }
            this.setVerifyEnabled(true);
        };
        this.mainHandler.postDelayed(this.pickupPhotoCheckRunnable, PHOTO_CHECK_DELAY_MS);
    }

    private void cancelPhotoCheckMock() {
        if (this.pickupPhotoCheckRunnable != null) {
            this.mainHandler.removeCallbacks(this.pickupPhotoCheckRunnable);
            this.pickupPhotoCheckRunnable = null;
        }
    }

    private void setVerifyEnabled(boolean enabled) {
        if (this.verifyDialog != null && this.verifyDialog.isShowing()) {
            this.verifyDialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(enabled);
        }
    }

    private void resetPickupPhoto() {
        this.cancelPhotoCheckMock();
        this.pickupPhotoView = null;
        this.pickupPhotoEmptyView = null;
        this.pickupPhotoButton = null;
        this.pickupPhotoCard = null;
        this.pickupPhotoCheckLayer = null;
        this.pickupPhotoCheckProgress = null;
        this.pickupPhotoCheckText = null;
        this.pickupPhotoVerifiedView = null;
        this.pickupPhotoVerified = false;
        this.verifyDialog = null;
        this.pickupPhotoBase64 = "";
        this.deletePendingPhoto();
    }

    private void deletePendingPhoto() {
        if (this.pendingPhotoFile != null) {
            if (this.pendingPhotoFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                this.pendingPhotoFile.delete();
            }
            this.pendingPhotoFile = null;
        }
    }

    /** 采样解码、按 EXIF 转正，并把最长边压到 1280。 */
    private static Bitmap decodePickupPhoto(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= PHOTO_MAX_EDGE
                || bounds.outHeight / (sample * 2) >= PHOTO_MAX_EDGE) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        if (bitmap == null) {
            return null;
        }
        bitmap = rotateByExif(bitmap, file);
        int maxSide = Math.max(bitmap.getWidth(), bitmap.getHeight());
        if (maxSide > PHOTO_MAX_EDGE) {
            float scale = (float) PHOTO_MAX_EDGE / maxSide;
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap,
                    Math.round(bitmap.getWidth() * scale),
                    Math.round(bitmap.getHeight() * scale), true);
            if (scaled != bitmap) {
                bitmap.recycle();
            }
            bitmap = scaled;
        }
        return bitmap;
    }

    private static Bitmap rotateByExif(Bitmap bitmap, File file) {
        int orientation;
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
        } catch (IOException e) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.postScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.postRotate(90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.postRotate(270);
                matrix.postScale(-1, 1);
                break;
            default:
                return bitmap;
        }
        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(),
                bitmap.getHeight(), matrix, true);
        if (rotated != bitmap) {
            bitmap.recycle();
        }
        return rotated;
    }

    private void loadFirstPage() {
        if (this.loading || this.isHidden() || !this.isSameAccount()) {
            this.stopRefreshing();
            return;
        }
        this.hasMore = true;
        this.load(true);
    }

    private void loadNextPage() {
        if (this.loading || !this.hasMore || !this.isSameAccount()) {
            return;
        }
        this.load(false);
    }

    private void load(boolean refresh) {
        this.loading = true;
        this.showLoadingState();
        int page = refresh ? 1 : this.nextPage;
        this.api.listPickupWaybills(page, PAGE_SIZE, this.searchQuery, result -> {
            this.loading = false;
            this.stopRefreshing();
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (!result.isSuccess()) {
                this.showLoadFailure(getString(R.string.staff_pickup_load_failed,
                        describe(result.getError())));
                return;
            }
            List<Waybill> data = result.getData();
            if (refresh) {
                this.adapter.submit(data);
            } else {
                this.adapter.append(data);
            }
            this.hasMore = data != null && data.size() == PAGE_SIZE;
            this.nextPage = page + 1;
            this.renderEmpty();
        });
    }

    private void renderEmpty() {
        int size = this.currentSize();
        boolean empty = size == 0;
        if (this.loadingView != null) {
            this.loadingView.setVisibility(View.GONE);
        }
        if (this.errorView != null) {
            this.errorView.setVisibility(View.GONE);
        }
        if (this.errorBannerView != null) {
            this.errorBannerView.setVisibility(View.GONE);
        }
        this.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        this.recyclerView.setVisibility(View.VISIBLE);
        View view = this.getView();
        if (empty && view != null) {
            TextView emptyText = view.findViewById(R.id.tv_staff_empty);
            if (!this.searchQuery.isEmpty()) {
                emptyText.setText(R.string.staff_search_empty);
            } else if (this.deliveryMode) {
                emptyText.setText(R.string.staff_delivery_empty);
            } else {
                emptyText.setText(R.string.staff_pickup_empty);
            }
        }
        this.updateSearchScope();
    }

    private int currentSize() {
        return this.deliveryMode ? this.deliveryTaskAdapter.size() : this.adapter.size();
    }

    private int currentTotalSize() {
        return this.deliveryMode ? this.deliveryTaskAdapter.totalSize() : this.adapter.totalSize();
    }

    /** 首屏或切换模式时展示加载态；当前模式已有旧数据时保留列表。 */
    private void showLoadingState() {
        boolean hasContent = this.currentSize() > 0;
        if (this.errorBannerView != null) {
            this.errorBannerView.setVisibility(View.GONE);
        }
        if (this.errorView != null) {
            this.errorView.setVisibility(View.GONE);
        }
        this.emptyView.setVisibility(View.GONE);
        if (this.loadingView != null) {
            this.loadingView.setVisibility(hasContent ? View.GONE : View.VISIBLE);
        }
        this.recyclerView.setVisibility(hasContent ? View.VISIBLE : View.INVISIBLE);
        this.updateSearchScope();
    }

    /** 加载失败：有旧数据时保留并在顶部提示；无数据时才展示错误视图与重试。 */
    private void showLoadFailure(String message) {
        if (this.loadingView != null) {
            this.loadingView.setVisibility(View.GONE);
        }
        boolean hasContent = this.currentTotalSize() > 0;
        if (!hasContent) {
            this.recyclerView.setVisibility(View.GONE);
            this.emptyView.setVisibility(View.GONE);
            this.errorBannerView.setVisibility(View.GONE);
            this.errorView.setVisibility(View.VISIBLE);
            this.errorTextView.setText(message);
            this.updateSearchScope();
            return;
        }
        this.renderEmpty();
        this.errorBannerView.setVisibility(View.VISIBLE);
        this.errorBannerTextView.setText(message);
    }

    private void updateSearchScope() {
        if (this.searchScopeView == null) {
            return;
        }
        boolean localSearch = this.deliveryMode && !this.searchQuery.isEmpty();
        if (!localSearch) {
            this.searchScopeView.setVisibility(View.GONE);
            return;
        }
        this.searchScopeView.setText(getString(R.string.staff_search_local_scope,
                this.currentTotalSize()));
        this.searchScopeView.setVisibility(View.VISIBLE);
    }

    private void onSearchChanged(String query) {
        this.searchQuery = query == null ? "" : query.trim();
        this.mainHandler.removeCallbacks(this.searchRunnable);
        this.updateSearchScope();
        if (this.deliveryMode) {
            // 派送任务后端没有 keyword，保留本地过滤。
            this.adapter.filter(this.searchQuery);
            this.deliveryTaskAdapter.filter(this.searchQuery);
            this.renderEmpty();
            return;
        }
        // 待揽收走后端 keyword，停止输入 300ms 后重新查询。
        this.mainHandler.postDelayed(this.searchRunnable, SEARCH_DEBOUNCE_MS);
    }

    private void applyServerSearch() {
        if (this.deliveryMode) {
            return;
        }
        this.adapter.filter("");
        this.loadFirstPage();
    }

    private void updateModeLabels() {
        View view = this.getView();
        if (view == null) {
            return;
        }
        Button pickupButton = view.findViewById(R.id.btn_mode_pickup);
        pickupButton.setText(this.modeLabel(R.string.staff_mode_pickup, this.pickupCount));
        Button deliveryButton = view.findViewById(R.id.btn_mode_delivery);
        deliveryButton.setText(this.modeLabel(R.string.staff_mode_delivery, this.deliveryCount));
    }

    private String modeLabel(int nameResId, int count) {
        String name = getString(nameResId);
        return count < 0
                ? getString(R.string.staff_mode_with_count_unknown, name)
                : getString(R.string.staff_mode_with_count, name, count);
    }

    /** 拉取两种模式的真实计数；失败时保留上一次值，未加载时按钮显示“—”。 */
    private void loadWorkSummary() {
        if (this.api == null || this.isHidden() || !this.isSameAccount()) {
            return;
        }
        this.api.getWorkSummary(result -> {
            if (!this.isAdded() || !this.isSameAccount()
                    || !result.isSuccess() || result.getData() == null) {
                return;
            }
            WorkSummary summary = result.getData();
            this.pickupCount = summary.getPickupCount();
            this.deliveryCount = summary.getDeliveryTaskCount();
            this.updateModeLabels();
        });
    }

    private void stopRefreshing() {
        if (this.swipeRefresh != null && this.swipeRefresh.isRefreshing()) {
            this.swipeRefresh.setRefreshing(false);
        }
    }

    private void loadDelivery() {
        if (!this.deliveryMode || this.deliveryLoading || this.isHidden() || !this.isSameAccount()) {
            this.stopRefreshing();
            return;
        }
        this.deliveryLoading = true;
        this.showLoadingState();
        this.deliveryTaskApi.listTasks(result -> {
            this.deliveryLoading = false;
            this.stopRefreshing();
            if (!this.isAdded() || !this.isSameAccount() || !this.deliveryMode) {
                return;
            }
            if (!result.isSuccess()) {
                this.showLoadFailure(getString(R.string.staff_delivery_load_failed,
                        describe(result.getError())));
                return;
            }
            this.deliveryTaskAdapter.submit(result.getData());
            this.renderEmpty();
        });
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
