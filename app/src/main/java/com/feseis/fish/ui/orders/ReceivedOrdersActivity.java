package com.feseis.fish.ui.orders;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;

/**
 * 我收的：收件方运单列表，复用订单页的筛选、搜索与分页。
 */
public class ReceivedOrdersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_received_orders);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.received_orders_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });
        this.findViewById(R.id.tv_received_orders_back).setOnClickListener(v -> this.finish());
        if (savedInstanceState == null) {
            this.getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_received_orders,
                            OrdersFragment.newInstance(OrdersFragment.SCOPE_RECEIVED, false))
                    .commit();
        }
    }
}
