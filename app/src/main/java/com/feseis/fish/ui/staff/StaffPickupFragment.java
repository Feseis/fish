package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.Waybill;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * 物流工作台：待揽收与待派送切换；揽收需输入运单号与发货码核验。
 */
public class StaffPickupFragment extends Fragment {

    private static final int PAGE_SIZE = 20;
    private static final int DELIVERY_PAGE_SIZE = 50;

    private LogisticsApi api;
    private StaffPickupAdapter adapter;
    private StaffDeliveryAdapter deliveryAdapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;
    private boolean deliveryMode;
    private boolean deliveryLoading;
    private String accountId = "";

    private final StaffDeliveryAdapter.Listener deliveryListener = new StaffDeliveryAdapter.Listener() {
        @Override
        public void onStart(Waybill waybill) {
            StaffPickupFragment.this.startDelivery(waybill);
        }

        @Override
        public void onSign(Waybill waybill) {
            StaffPickupFragment.this.showSignDialog(waybill);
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
        this.recyclerView = view.findViewById(R.id.rv_staff_pickup);
        this.emptyView = view.findViewById(R.id.empty_staff_pickup);
        this.adapter = new StaffPickupAdapter();
        this.deliveryAdapter = new StaffDeliveryAdapter(this.deliveryListener);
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
        view.findViewById(R.id.btn_staff_pickup_verify)
                .setOnClickListener(v -> this.showVerifyDialog());

        MaterialButtonToggleGroup toggle = view.findViewById(R.id.toggle_staff_mode);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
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
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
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
            view.findViewById(R.id.btn_staff_pickup_verify)
                    .setVisibility(this.deliveryMode ? View.GONE : View.VISIBLE);
            TextView emptyText = view.findViewById(R.id.tv_staff_empty);
            emptyText.setText(this.deliveryMode
                    ? R.string.staff_delivery_empty : R.string.staff_pickup_empty);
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

    private void showVerifyDialog() {
        View content = this.getLayoutInflater().inflate(R.layout.dialog_pickup_verify, null);
        TextInputEditText waybillInput = content.findViewById(R.id.et_pickup_waybill_no);
        TextInputEditText codeInput = content.findViewById(R.id.et_pickup_code);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.staff_pickup_verify_title)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.staff_pickup_verify_confirm,
                        (dialog, which) -> this.verify(waybillInput, codeInput))
                .show();
    }

    private void verify(TextInputEditText waybillInput, TextInputEditText codeInput) {
        String waybillNo = waybillInput.getText() == null
                ? "" : waybillInput.getText().toString().trim();
        String pickupCode = codeInput.getText() == null
                ? "" : codeInput.getText().toString().trim();
        if (waybillNo.isEmpty() || pickupCode.isEmpty()) {
            Toast.makeText(requireContext(), R.string.staff_pickup_verify_missing,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        this.api.verifyPickup(waybillNo, pickupCode, result -> {
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.staff_pickup_success,
                        Toast.LENGTH_SHORT).show();
                this.loadFirstPage();
                return;
            }
            Toast.makeText(requireContext(),
                    getString(R.string.staff_pickup_failed, describe(result.getError())),
                    Toast.LENGTH_SHORT).show();
        });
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
