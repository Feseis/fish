package com.feseis.fish.ui.orders;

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

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.ui.auth.LoginGate;

import java.util.List;

/**
 * 订单页：当前账号运单列表，滚动分页，点击进入详情。
 */
public class OrdersFragment extends Fragment {

    private static final int PAGE_SIZE = 20;

    private LogisticsApi api;
    private WaybillAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private View guestView;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.api = LogisticsApiProvider.get(requireContext());
        this.recyclerView = view.findViewById(R.id.rv_orders);
        this.emptyView = view.findViewById(R.id.empty_orders);
        this.guestView = view.findViewById(R.id.layout_orders_guest);
        view.findViewById(R.id.btn_orders_login).setOnClickListener(v -> LoginGate.start(this));
        this.adapter = new WaybillAdapter(this::openDetail);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        this.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                LinearLayoutManager manager = (LinearLayoutManager) rv.getLayoutManager();
                if (manager != null && manager.findLastVisibleItemPosition()
                        >= OrdersFragment.this.adapter.size() - 3) {
                    OrdersFragment.this.loadNextPage();
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        this.renderSessionState();
    }

    private void renderSessionState() {
        boolean guest = !SessionStore.get().isLoggedIn();
        this.guestView.setVisibility(guest ? View.VISIBLE : View.GONE);
        if (guest) {
            this.recyclerView.setVisibility(View.GONE);
            this.emptyView.setVisibility(View.GONE);
            return;
        }
        this.loadFirstPage();
    }

    private void openDetail(Waybill waybill) {
        this.startActivity(WaybillDetailActivity.newIntent(
                requireContext(), waybill.getWaybillId()));
    }

    private void loadFirstPage() {
        if (this.loading || !SessionStore.get().isLoggedIn()) {
            return;
        }
        this.hasMore = true;
        this.load(true);
    }

    private void loadNextPage() {
        if (this.loading || !this.hasMore) {
            return;
        }
        this.load(false);
    }

    private void load(boolean refresh) {
        this.loading = true;
        int page = refresh ? 1 : this.nextPage;
        this.api.listWaybills(page, PAGE_SIZE, result -> {
            this.loading = false;
            if (!this.isAdded()) {
                return;
            }
            if (!result.isSuccess()) {
                Toast.makeText(requireContext(),
                        getString(R.string.orders_load_failed, describe(result.getError())),
                        Toast.LENGTH_SHORT).show();
                if (refresh) {
                    this.adapter.submit(null);
                }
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
