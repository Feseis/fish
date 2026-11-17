package com.feseis.fish.ui.main;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.PersistentSessionStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.StaffMe;
import com.feseis.fish.ui.home.HomeFragment;
import com.feseis.fish.ui.orders.OrdersFragment;
import com.feseis.fish.ui.profile.ProfileFragment;
import com.feseis.fish.ui.staff.StaffHandoverFragment;
import com.feseis.fish.ui.staff.StaffPickupFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * App 唯一入口：底部导航 + 首页/订单/物流/我的。
 * 未登录时以访客态展示首页；存在本地会话时后台静默恢复。
 */
public class HomeActivity extends AppCompatActivity {

    /** 重建首页时保留当前 tab。 */
    public static final String EXTRA_TAB = "extra_tab";

    private static final String TAG_HOME = "home";
    private static final String TAG_ORDERS = "orders";
    private static final String TAG_WORK = "work";
    private static final String TAG_PROFILE = "profile";

    private BottomNavigationView bottomNav;
    private String displayedAccountId = "";
    private boolean displayedLoggedIn;
    private boolean resumed;
    private int staffRole;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.home_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.bottomNav = this.findViewById(R.id.bottom_nav);
        this.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                this.show(TAG_HOME, new HomeFragment());
                return true;
            }
            if (id == R.id.nav_orders) {
                this.show(TAG_ORDERS, new OrdersFragment());
                return true;
            }
            if (id == R.id.nav_work) {
                this.show(TAG_WORK, this.workFragment());
                return true;
            }
            if (id == R.id.nav_profile) {
                this.show(TAG_PROFILE, new ProfileFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            int tab = this.getIntent().getIntExtra(EXTRA_TAB, R.id.nav_home);
            if (tab == R.id.nav_work && !this.canShowWorkTab()) {
                tab = R.id.nav_home;
            }
            this.bottomNav.setSelectedItemId(tab);
        }

        LoginResult session = SessionStore.get().getSession();
        this.displayedLoggedIn = session != null;
        this.displayedAccountId = session == null ? "" : session.getAccountId();
        AccountStore.Account active = AccountStore.getActive();
        this.staffRole = active == null ? 0 : active.getStaffRole();

        if (!this.displayedLoggedIn && this.hasRestorableSession()) {
            this.restoreSessionSilently();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.resumed = true;
        LoginResult session = SessionStore.get().getSession();
        boolean loggedIn = session != null;
        String accountId = session == null ? "" : session.getAccountId();
        // 登录、退出、静默恢复、切号都会在这里统一重建首页
        if (loggedIn != this.displayedLoggedIn
                || !accountId.equals(this.displayedAccountId)) {
            this.restartHome();
            return;
        }
        this.refreshStaffEntry();
    }

    @Override
    protected void onPause() {
        this.resumed = false;
        super.onPause();
    }

    /** Profile 的“我的订单”等入口切 tab 使用。 */
    public void selectTab(int itemId) {
        if (this.bottomNav != null) {
            this.bottomNav.setSelectedItemId(itemId);
        }
    }

    private boolean hasRestorableSession() {
        AccountStore.Account active = AccountStore.getActive();
        if (active != null && active.isExpired()) {
            return false;
        }
        if (PersistentSessionStore.hasSession()) {
            return true;
        }
        return active != null && active.getRefreshToken() != null
                && !active.getRefreshToken().isEmpty();
    }

    /** 有本地会话时后台恢复；失败保持访客，不阻塞首页展示。 */
    private void restoreSessionSilently() {
        TokenRefresher.restore(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (result == TokenRefresher.RESULT_OK
                    && SessionStore.get().isLoggedIn() && this.resumed) {
                this.restartHome();
            }
        });
    }

    private void restartHome() {
        int tab = this.bottomNav == null
                ? R.id.nav_home : this.bottomNav.getSelectedItemId();
        if (tab == R.id.nav_work && !this.canShowWorkTab()) {
            tab = R.id.nav_home;
        }
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra(EXTRA_TAB, tab);
        this.startActivity(intent);
        this.finish();
    }

    /** 物流 tab 只对 auth 角色含 2 的账号开放；员工记录由 refreshStaffEntry 二次校验。 */
    private boolean canShowWorkTab() {
        LoginResult session = SessionStore.get().getSession();
        return session != null && session.getRoles().contains(2);
    }

    /** auth 角色只做预筛，最终以 logistics 的员工记录为准。 */
    private void refreshStaffEntry() {
        LoginResult session = SessionStore.get().getSession();
        if (session == null) {
            this.setWorkEntryVisible(false);
            return;
        }
        String accountId = session.getAccountId();
        LogisticsApiProvider.get(this).getStaffMe(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            // 切号后旧请求的结果不能作用到新账号上
            LoginResult now = SessionStore.get().getSession();
            if (now == null || !now.getAccountId().equals(accountId)) {
                return;
            }
            StaffMe me = result.isSuccess() ? result.getData() : null;
            if (me != null) {
                this.staffRole = me.getStaffRole();
                AccountStore.updateStaffRole(accountId, me.getStaffRole());
                AccountStore.addRole(accountId, 2);
                SessionStore.get().addRole(2);
            }
            boolean canWork = me != null
                    && ((me.getStaffRole() == 1 && me.getSiteType() == 1) || me.getStaffRole() == 3);
            this.setWorkEntryVisible(canWork);
            this.refreshWorkFragment();
        });
    }

    /** 岗位晚于页面缓存到达时，替换成对应的物流页面。 */
    private void refreshWorkFragment() {
        if (this.bottomNav == null || this.bottomNav.getSelectedItemId() != R.id.nav_work) {
            return;
        }
        Fragment existing = this.getSupportFragmentManager().findFragmentByTag(TAG_WORK);
        boolean needHandover = this.staffRole == 3;
        if (needHandover && existing instanceof StaffPickupFragment) {
            this.getSupportFragmentManager().beginTransaction().remove(existing).commitNow();
            this.show(TAG_WORK, new StaffHandoverFragment());
        } else if (!needHandover && existing instanceof StaffHandoverFragment) {
            this.getSupportFragmentManager().beginTransaction().remove(existing).commitNow();
            this.show(TAG_WORK, new StaffPickupFragment());
        }
    }

    private Fragment workFragment() {
        return this.staffRole == 3 ? new StaffHandoverFragment() : new StaffPickupFragment();
    }

    private void setWorkEntryVisible(boolean visible) {
        MenuItem item = this.bottomNav.getMenu().findItem(R.id.nav_work);
        if (item == null) {
            return;
        }
        item.setVisible(visible);
        if (!visible && this.bottomNav.getSelectedItemId() == R.id.nav_work) {
            this.bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    /** 首次 add，之后只 hide/show，避免切 tab 重建地图与定位客户端。 */
    private void show(String tag, Fragment fallback) {
        FragmentManager manager = this.getSupportFragmentManager();
        Fragment target = manager.findFragmentByTag(tag);
        FragmentTransaction transaction = manager.beginTransaction();
        for (Fragment fragment : manager.getFragments()) {
            if (fragment != target && fragment.isAdded()) {
                transaction.hide(fragment);
            }
        }
        if (target == null) {
            transaction.add(R.id.fragment_container, fallback, tag);
        } else {
            transaction.show(target);
        }
        transaction.commit();
    }
}
