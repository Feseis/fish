package com.feseis.fish.ui.orders;

import com.feseis.fish.R;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.api.LogisticsApi;
import com.feseis.fish.payment.api.PaymentApi;
import com.feseis.fish.payment.api.PaymentApiProvider;
import com.feseis.fish.payment.model.PaymentOrder;
import com.feseis.fish.ui.payment.PaymentActivity;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.Waybill;
import com.feseis.fish.ui.auth.LoginGate;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/**
 * 订单页：当前账号运单列表，滚动分页，点击进入详情。
 */
public class OrdersFragment extends Fragment {

    private static final int PAGE_SIZE = 20;
    private static final long SEARCH_DEBOUNCE_MS = 300L;
    public static final String SCOPE_SENT = "sent";
    public static final String SCOPE_RECEIVED = "received";
    private static final String ARG_SCOPE = "arg_scope";
    private static final String ARG_SHOW_UNPAID = "arg_show_unpaid";
    private static final String TAB_ALL = "all";
    private static final String TAB_UNPAID = "unpaid";
    private static final String TAB_PICKUP = "pickup";
    private static final String TAB_SHIPPING = "shipping";
    private static final String TAB_COMPLETED = "completed";
    private static final String TAB_AFTER_SALE = "afterSale";
    private static final String TAB_OTHER = "other";

    private LogisticsApi api;
    private PaymentApi paymentApi;
    private WaybillAdapter adapter;
    private RecyclerView recyclerView;
    private TabLayout tabLayout;
    private SwipeRefreshLayout swipeRefresh;
    private View searchLayout;
    private EditText searchInput;
    private View emptyView;
    private View guestView;
    private String tab = TAB_ALL;
    private String keyword = "";
    private String scope = SCOPE_SENT;
    private boolean showUnpaid = true;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = this::applySearch;
    private int requestSeq;
    private int nextPage = 1;
    private boolean loading;
    private boolean hasMore = true;

    public static OrdersFragment newInstance(String scope, boolean showUnpaid) {
        OrdersFragment fragment = new OrdersFragment();
        Bundle args = new Bundle();
        args.putString(ARG_SCOPE, scope);
        args.putBoolean(ARG_SHOW_UNPAID, showUnpaid);
        fragment.setArguments(args);
        return fragment;
    }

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
        this.paymentApi = PaymentApiProvider.get(requireContext());
        this.recyclerView = view.findViewById(R.id.rv_orders);
        this.tabLayout = view.findViewById(R.id.tab_orders);
        this.emptyView = view.findViewById(R.id.empty_orders);
        this.guestView = view.findViewById(R.id.layout_orders_guest);
        this.searchLayout = view.findViewById(R.id.layout_orders_search);
        this.searchInput = view.findViewById(R.id.et_orders_search);
        this.swipeRefresh = view.findViewById(R.id.swipe_orders);
        this.swipeRefresh.setOnRefreshListener(this::loadFirstPage);
        this.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                OrdersFragment.this.scheduleSearch();
            }
        });
        view.findViewById(R.id.btn_orders_login).setOnClickListener(v -> LoginGate.start(this));
        this.adapter = new WaybillAdapter(this::openDetail);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.recyclerView.setAdapter(this.adapter);
        Bundle args = this.getArguments();
        if (args != null) {
            this.scope = args.getString(ARG_SCOPE, SCOPE_SENT);
            this.showUnpaid = args.getBoolean(ARG_SHOW_UNPAID, true);
        }
        if (SCOPE_RECEIVED.equals(this.scope)) {
            this.searchInput.setHint(R.string.orders_search_hint_received);
        }
        this.setupTabs();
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
        if (!this.loading && SessionStore.get().isLoggedIn()) {
            this.load(true);
        }
        this.checkArrears();
    }

    /** 有退回运费欠费时在列表上方提示，点击进入收银台结清。 */
    private void checkArrears() {
        LoginResult session = SessionStore.get().getSession();
        if (session == null || session.getPhone() == null || session.getPhone().isEmpty()) {
            return;
        }
        this.paymentApi.arrears(session.getPhone(), result -> {
            if (!this.isAdded() || !result.isSuccess()
                    || result.getData() == null || result.getData().isEmpty()) {
                return;
            }
            PaymentOrder first = result.getData().get(0);
            com.google.android.material.snackbar.Snackbar.make(this.recyclerView,
                            this.getString(R.string.orders_arrears_hint, result.getData().size()),
                            com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                    .setAction(R.string.orders_arrears_action, v -> this.startActivity(
                            PaymentActivity.newIntentForPayment(requireContext(),
                                    first.getPaymentId())))
                    .show();
        });
    }

    private void setupTabs() {
        this.addTab(R.string.orders_tab_all, TAB_ALL);
        if (this.showUnpaid) {
            this.addTab(R.string.orders_tab_unpaid, TAB_UNPAID);
        }
        this.addTab(R.string.orders_tab_pickup, TAB_PICKUP);
        this.addTab(R.string.orders_tab_shipping, TAB_SHIPPING);
        this.addTab(R.string.orders_tab_completed, TAB_COMPLETED);
        this.addTab(R.string.orders_tab_after_sale, TAB_AFTER_SALE);
        this.addTab(R.string.orders_tab_other, TAB_OTHER);
        this.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab selected) {
                OrdersFragment.this.selectTab((String) selected.getTag());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab selected) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab selected) {
            }
        });
    }

    private void addTab(int textRes, String tag) {
        this.tabLayout.addTab(this.tabLayout.newTab().setText(textRes).setTag(tag));
    }

    private void selectTab(String newTab) {
        if (newTab == null || newTab.equals(this.tab)) {
            return;
        }
        this.tab = newTab;
        this.resetAndLoad();
    }

    private void renderSessionState() {
        boolean guest = !SessionStore.get().isLoggedIn();
        this.tabLayout.setVisibility(guest ? View.GONE : View.VISIBLE);
        this.searchLayout.setVisibility(guest ? View.GONE : View.VISIBLE);
        this.guestView.setVisibility(guest ? View.VISIBLE : View.GONE);
        if (guest) {
            this.recyclerView.setVisibility(View.GONE);
            this.emptyView.setVisibility(View.GONE);
            this.swipeRefresh.setVisibility(View.GONE);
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
            this.stopRefreshing();
            return;
        }
        this.hasMore = true;
        this.load(true);
    }

    /** 输入停止 300ms 后再发起搜索，避免逐字请求。 */
    private void scheduleSearch() {
        this.searchHandler.removeCallbacks(this.searchRunnable);
        this.searchHandler.postDelayed(this.searchRunnable, SEARCH_DEBOUNCE_MS);
    }

    private void applySearch() {
        String query = this.searchInput == null || this.searchInput.getText() == null
                ? "" : this.searchInput.getText().toString().trim();
        if (query.equals(this.keyword)) {
            return;
        }
        this.keyword = query;
        this.resetAndLoad();
    }

    /** 清空列表并从第一页重新加载，tab 切换、搜索与刷新共用。 */
    private void resetAndLoad() {
        this.loading = false;
        this.hasMore = true;
        this.nextPage = 1;
        this.adapter.submit(null);
        this.emptyView.setVisibility(View.GONE);
        this.recyclerView.setVisibility(View.GONE);
        this.loadFirstPage();
    }

    private void stopRefreshing() {
        if (this.swipeRefresh != null && this.swipeRefresh.isRefreshing()) {
            this.swipeRefresh.setRefreshing(false);
        }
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
        int seq = ++this.requestSeq;
        this.api.listWaybills(page, PAGE_SIZE, this.tab, this.scope, this.keyword, result -> {
            if (seq != this.requestSeq) {
                return;
            }
            this.loading = false;
            this.stopRefreshing();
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
        this.swipeRefresh.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        this.searchHandler.removeCallbacks(this.searchRunnable);
        super.onDestroyView();
    }

    private static String describe(AuthError error) {
        if (error == null) {
            return "";
        }
        return error.getMessage() == null ? "" : error.getMessage();
    }
}
