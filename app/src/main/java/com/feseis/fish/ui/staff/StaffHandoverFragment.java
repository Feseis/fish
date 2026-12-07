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
import com.feseis.fish.logistics.model.StaffHandover;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.List;

/**
 * 司机工作台：分配给我的待装车/在途交接单。
 */
public class StaffHandoverFragment extends Fragment {

    private static final String SCOPE_ACTIVE = "active";
    private static final String SCOPE_HISTORY = "history";

    private LogisticsApi api;
    private StaffHandoverAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private boolean loading;
    private int requestSeq;
    private String scope = SCOPE_ACTIVE;
    private String accountId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_staff_handover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LoginResult session = SessionStore.get().getSession();
        this.accountId = session == null ? "" : session.getAccountId();
        this.api = LogisticsApiProvider.get(requireContext());
        this.recyclerView = view.findViewById(R.id.rv_staff_handover);
        this.emptyView = view.findViewById(R.id.empty_staff_handover);
        this.adapter = new StaffHandoverAdapter(this::openDetail);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        MaterialButtonToggleGroup scopeToggle = view.findViewById(R.id.toggle_handover_scope);
        scopeToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            this.scope = checkedId == R.id.btn_handover_history
                    ? SCOPE_HISTORY : SCOPE_ACTIVE;
            this.loading = false;
            this.adapter.submit(null);
            this.emptyView.setVisibility(View.GONE);
            this.load();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        this.load();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            this.load();
        }
    }

    private boolean isSameAccount() {
        LoginResult session = SessionStore.get().getSession();
        return session != null && !this.accountId.isEmpty()
                && this.accountId.equals(session.getAccountId());
    }

    private void load() {
        if (this.loading || this.isHidden() || !this.isSameAccount()) {
            return;
        }
        this.loading = true;
        int seq = ++this.requestSeq;
        this.api.listStaffHandovers(this.scope, result -> {
            if (seq != this.requestSeq) {
                return;
            }
            this.loading = false;
            if (!this.isAdded() || !this.isSameAccount()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.staff_handover_load_failed, describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                this.renderEmpty();
                return;
            }
            List<StaffHandover> data = result.getData();
            this.adapter.submit(data);
            this.renderEmpty();
        });
    }

    private void openDetail(StaffHandover handover) {
        this.startActivity(StaffHandoverDetailActivity.newIntent(
                requireContext(), handover.getHandoverId()));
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
