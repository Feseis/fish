package com.feseis.fish.ui.settings;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;
import com.feseis.fish.ui.account.AccountCenterActivity;
import com.feseis.fish.ui.auth.LoginGate;

/**
 * 设置：当前只承载账号中心入口。
 */
public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.settings_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.findViewById(R.id.tv_settings_back).setOnClickListener(v -> this.finish());
        this.findViewById(R.id.entry_account_center).setOnClickListener(v -> {
            if (!LoginGate.isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(this, AccountCenterActivity.class));
        });
    }
}
