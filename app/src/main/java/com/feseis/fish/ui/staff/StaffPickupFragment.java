package com.feseis.fish.ui.staff;

import com.feseis.fish.R;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * 物流工作台：本网点待揽收列表，只告知上门地址；揽收需输入运单号与发货码核验。
 */
public class StaffPickupFragment extends Fragment {

    private static final int PAGE_SIZE = 20;

    private LogisticsApi api;
    private StaffPickupAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;
    private String accountId = "";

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
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        this.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                LinearLayoutManager manager = (LinearLayoutManager) rv.getLayoutManager();
                if (manager != null && manager.findLastVisibleItemPosition()
                        >= StaffPickupFragment.this.adapter.size() - 3) {
                    StaffPickupFragment.this.loadNextPage();
                }
            }
        });
        view.findViewById(R.id.btn_staff_pickup_verify)
                .setOnClickListener(v -> this.showVerifyDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        this.loadFirstPage();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            this.loadFirstPage();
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
        boolean empty = this.adapter.size() == 0;
        this.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        this.recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
