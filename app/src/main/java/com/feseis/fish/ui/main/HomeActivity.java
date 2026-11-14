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

import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.api.LogisticsApiProvider;
import com.feseis.fish.logistics.model.StaffMe;
import com.feseis.fish.ui.home.HomeFragment;
import com.feseis.fish.ui.launch.MainActivity;
import com.feseis.fish.ui.orders.OrdersFragment;
import com.feseis.fish.ui.profile.ProfileFragment;
import com.feseis.fish.ui.staff.StaffPickupFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * 登录后的主容器：底部导航 + 三个页面。
 * 订单页暂为占位；我的页含「成为员工」入口。
 */
public class HomeActivity extends AppCompatActivity {

    private static final String TAG_HOME = "home";
    private static final String TAG_ORDERS = "orders";
    private static final String TAG_WORK = "work";
    private static final String TAG_PROFILE = "profile";

    private BottomNavigationView bottomNav;
    private String displayedAccountId = "";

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
                this.show(TAG_WORK, new StaffPickupFragment());
                return true;
            }
            if (id == R.id.nav_profile) {
                this.show(TAG_PROFILE, new ProfileFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            this.bottomNav.setSelectedItemId(R.id.nav_home);
        }
        LoginResult session = SessionStore.get().getSession();
        this.displayedAccountId = session == null ? "" : session.getAccountId();
    }

    @Override
    protected void onResume() {
        super.onResume();
        LoginResult session = SessionStore.get().getSession();
        if (session == null) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            this.startActivity(intent);
            this.finish();
            return;
        }
        // 切号页会停留在前台，返回首页时在这里按新账号重建，避免沿用旧账号页面
        if (!this.displayedAccountId.isEmpty()
                && !session.getAccountId().equals(this.displayedAccountId)) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            this.startActivity(intent);
            this.finish();
            return;
        }
        this.refreshStaffEntry();
    }

    /** auth 角色只做预筛，最终以 logistics 的员工记录为准。 */
    private void refreshStaffEntry() {
        LoginResult session = SessionStore.get().getSession();
        if (session == null || !session.getRoles().contains(2)) {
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
            this.setWorkEntryVisible(me != null
                    && me.getStaffRole() == 1 && me.getSiteType() == 1);
        });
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
