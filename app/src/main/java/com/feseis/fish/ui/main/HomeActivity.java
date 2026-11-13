package com.feseis.fish.ui.main;

import com.feseis.fish.R;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.feseis.fish.ui.home.HomeFragment;
import com.feseis.fish.ui.orders.OrdersFragment;
import com.feseis.fish.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * 登录后的主容器：底部导航 + 三个页面。
 * 订单页暂为占位；我的页含「成为员工」入口。
 */
public class HomeActivity extends AppCompatActivity {

    private static final String TAG_HOME = "home";
    private static final String TAG_ORDERS = "orders";
    private static final String TAG_PROFILE = "profile";

    private BottomNavigationView bottomNav;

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
            if (id == R.id.nav_profile) {
                this.show(TAG_PROFILE, new ProfileFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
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
