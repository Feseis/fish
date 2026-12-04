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
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.concurrent.AppExecutors;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.logistics.model.WaybillAddress;
import com.feseis.fish.payment.api.PaymentApi;
import com.feseis.fish.payment.api.PaymentApiProvider;
import com.feseis.fish.payment.model.PaymentOrder;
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
    private static final int DELIVERY_PAGE_SIZE = 50;
    private static final int PHOTO_MAX_EDGE = 1280;
    private static final int PHOTO_QUALITY = 75;
    /** 身份证信息核验 Mock 的固定耗时。 */
    private static final long PHOTO_CHECK_DELAY_MS = 1000L;

    private LogisticsApi api;
    private PaymentApi paymentApi;
    private StaffPickupAdapter adapter;
    private StaffDeliveryAdapter deliveryAdapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;
    private boolean deliveryMode;
    private boolean returnMode;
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
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String pickupPhotoBase64 = "";
    private File pendingPhotoFile;

    private final StaffPickupAdapter.Listener pickupListener = waybill -> {
        if (this.returnMode) {
            this.confirmReturnSign(waybill);
            return;
        }
        this.showVerifyDialog(waybill);
    };

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), this::onPhotoTaken);

    private final StaffDeliveryAdapter.Listener deliveryListener = new StaffDeliveryAdapter.Listener() {
        @Override
        public void onStart(Waybill waybill) {
            StaffPickupFragment.this.startDelivery(waybill);
        }

        @Override
        public void onSign(Waybill waybill) {
            StaffPickupFragment.this.showPayOrSign(waybill);
        }

        @Override
        public void onFail(Waybill waybill) {
            StaffPickupFragment.this.confirmDeliverFail(waybill);
        }
    };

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
        this.paymentApi = PaymentApiProvider.get(requireContext());
        this.recyclerView = view.findViewById(R.id.rv_staff_pickup);
        this.emptyView = view.findViewById(R.id.empty_staff_pickup);
        this.adapter = new StaffPickupAdapter(this.pickupListener);
        this.deliveryAdapter = new StaffDeliveryAdapter(this.deliveryListener);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        this.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (StaffPickupFragment.this.deliveryMode
                        || StaffPickupFragment.this.returnMode) {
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
            this.returnMode = checkedId == R.id.btn_mode_return;
            this.deliveryMode = checkedId == R.id.btn_mode_delivery;
            this.applyMode();
        });
        this.applyMode(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        this.loadCurrentMode();
    }

    @Override
    public void onDestroyView() {
        this.cancelPhotoCheckMock();
        super.onDestroyView();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            this.loadCurrentMode();
        }
    }

    private void loadCurrentMode() {
        if (this.deliveryMode) {
            this.loadDelivery();
        } else if (this.returnMode) {
            this.loadReturnSign();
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
                    : this.returnMode
                            ? R.string.staff_return_sign_empty
                            : R.string.staff_pickup_empty);
        }
        this.recyclerView.setAdapter(this.deliveryMode ? this.deliveryAdapter : this.adapter);
        this.renderEmpty();
        if (load) {
            this.loadCurrentMode();
        }
    }

    /** 切号后旧页面不得再用新会话请求员工接口。 */
    private boolean isSameAccount() {
        LoginResult session = SessionStore.get().getSession();
        return session != null && !this.accountId.isEmpty()
                && this.accountId.equals(session.getAccountId());
    }

    private void showVerifyDialog(Waybill waybill) {
        View content = this.getLayoutInflater().inflate(R.layout.dialog_pickup_verify, null);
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
        int page = refresh ? 1 : this.nextPage;
        this.api.listPickupWaybills(page, PAGE_SIZE, result -> {
            this.loading = false;
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_pickup_load_failed, describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                this.renderEmpty();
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
        int size = this.deliveryMode ? this.deliveryAdapter.size() : this.adapter.size();
        boolean empty = size == 0;
        this.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        this.recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void loadDelivery() {
        if (!this.deliveryMode || this.deliveryLoading || this.isHidden() || !this.isSameAccount()) {
            return;
        }
        this.deliveryLoading = true;
        this.api.listDeliveryWaybills(1, DELIVERY_PAGE_SIZE, result -> {
            this.deliveryLoading = false;
            if (!this.isAdded() || !this.isSameAccount() || !this.deliveryMode) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_delivery_load_failed, describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                this.renderEmpty();
                return;
            }
            this.deliveryAdapter.submit(result.getData());
            this.renderEmpty();
        });
    }

    private void loadReturnSign() {
        if (!this.returnMode || this.isHidden() || !this.isSameAccount()) {
            return;
        }
        this.api.listReturnSignWaybills(result -> {
            if (!this.isAdded() || !this.isSameAccount() || !this.returnMode) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_return_sign_load_failed,
                                describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                this.renderEmpty();
                return;
            }
            this.adapter.submit(result.getData());
            this.renderEmpty();
        });
    }

    private void confirmReturnSign(Waybill waybill) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_return_sign_title)
                .setMessage(getString(R.string.staff_return_sign_message, waybill.getWaybillNo()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_return_sign_confirm,
                        (dialog, which) -> this.returnSign(waybill))
                .show();
    }

    private void returnSign(Waybill waybill) {
        this.api.returnSign(waybill.getWaybillId(), result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.staff_return_sign_success,
                        Toast.LENGTH_SHORT).show();
                this.loadReturnSign();
                return;
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_return_sign_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void startDelivery(Waybill waybill) {
        this.api.startDelivery(waybill.getWaybillId(), result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.staff_delivery_start_success,
                        Toast.LENGTH_SHORT).show();
                this.loadDelivery();
                return;
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_delivery_start_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
    }

    /** 到付运单先展示收款码，确认支付后再走签收；寄付直接签收。 */
    private void showPayOrSign(Waybill waybill) {
        if (waybill.getPayMethod() != 2) {
            this.showSignDialog(waybill);
            return;
        }
        this.paymentApi.findByBiz(1, waybill.getWaybillId(), result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            PaymentOrder pending = null;
            if (result.isSuccess() && result.getData() != null) {
                for (PaymentOrder order : result.getData()) {
                    if (order.getStatus() == 1) {
                        pending = order;
                        break;
                    }
                }
            }
            if (pending == null || pending.getQrCode() == null || pending.getQrCode().isBlank()) {
                Toast.makeText(requireContext(), R.string.staff_collect_unavailable,
                        Toast.LENGTH_SHORT).show();
                return;
            }
            PaymentOrder order = pending;
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.staff_collect_title)
                    .setMessage(getString(R.string.staff_collect_message, order.getQrCode()))
                    .setPositiveButton(R.string.staff_collect_paid,
                            (dialog, which) -> this.syncCollect(order, waybill))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private void syncCollect(PaymentOrder order, Waybill waybill) {
        this.paymentApi.sync(order.getPaymentId(), result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess() && result.getData() != null
                    && result.getData().getStatus() == 2) {
                Toast.makeText(requireContext(), R.string.staff_collect_success,
                        Toast.LENGTH_SHORT).show();
                this.showSignDialog(waybill);
                return;
            }
            Toast.makeText(requireContext(), R.string.staff_collect_pending,
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void showSignDialog(Waybill waybill) {
        String[] options = {
                getString(R.string.staff_delivery_sign_self),
                getString(R.string.staff_delivery_sign_other)
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_delivery_sign_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        this.deliver(waybill, 1, "", "");
                    } else {
                        this.showOtherSignDialog(waybill);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showOtherSignDialog(Waybill waybill) {
        View content = this.getLayoutInflater().inflate(R.layout.dialog_deliver_sign, null);
        TextInputEditText nameInput = content.findViewById(R.id.et_deliver_sign_name);
        TextInputEditText phoneInput = content.findViewById(R.id.et_deliver_sign_phone);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_delivery_sign_other)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_delivery_sign_confirm, (dialog, which) -> {
                    String name = nameInput.getText() == null
                            ? "" : nameInput.getText().toString().trim();
                    String phone = phoneInput.getText() == null
                            ? "" : phoneInput.getText().toString().trim();
                    if (name.isEmpty() || !phone.matches("^1[3-9]\\d{9}$")) {
                        Toast.makeText(requireContext(), R.string.staff_delivery_sign_missing,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    this.deliver(waybill, 2, name, phone);
                })
                .show();
    }

    private void deliver(Waybill waybill, int signType, String signName, String signPhone) {
        this.api.deliver(waybill.getWaybillId(), signType, signName, signPhone, result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.staff_delivery_sign_success,
                        Toast.LENGTH_SHORT).show();
                this.loadDelivery();
                return;
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_delivery_sign_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void confirmDeliverFail(Waybill waybill) {
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.staff_delivery_fail_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> this.deliverFail(waybill))
                .show();
    }

    private void deliverFail(Waybill waybill) {
        this.api.deliverFail(waybill.getWaybillId(), result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.staff_delivery_fail_success,
                        Toast.LENGTH_SHORT).show();
                this.loadDelivery();
                return;
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_delivery_fail_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
