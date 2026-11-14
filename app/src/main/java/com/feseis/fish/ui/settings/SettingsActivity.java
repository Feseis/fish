package com.feseis.fish.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.ui.launch.MainActivity;

/**
 * 设置页：顶部功能入口（账号资料占位），底部沉底账号切换与退出登录。
 */
public class SettingsActivity extends AppCompatActivity {

    private View logoutButton;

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
        this.findViewById(R.id.entry_account_profile).setOnClickListener(v ->
                Toast.makeText(this, R.string.settings_coming_soon, Toast.LENGTH_SHORT).show());
        this.findViewById(R.id.btn_switch_account).setOnClickListener(v ->
                this.startActivity(new Intent(this, AccountSwitchActivity.class)));
        this.logoutButton = this.findViewById(R.id.btn_logout_account);
        this.logoutButton.setOnClickListener(v -> this.confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 退出回调可能发生在页面重建期间，这里兜底：没有会话就回启动页
        if (!SessionStore.get().isLoggedIn()) {
            this.goLaunch();
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.settings_logout_confirm_message)
                .setNegativeButton(R.string.settings_logout_cancel, null)
                .setPositiveButton(R.string.settings_logout_confirm,
                        (dialog, which) -> this.logout())
                .show();
    }

    /** 只退当前账号，其他已保存账号保留；本地清理不依赖接口是否成功。 */
    private void logout() {
        this.logoutButton.setEnabled(false);
        AuthApiProvider.get().logout(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            Toast.makeText(this, R.string.main_logout_success, Toast.LENGTH_SHORT).show();
            this.goLaunch();
        });
    }

    private void goLaunch() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intent);
        this.finish();
    }
}
