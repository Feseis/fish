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
import com.feseis.fish.ui.auth.LoginGate;
import com.feseis.fish.ui.main.HomeActivity;

/**
 * 设置页：顶部账号资料占位、连接服务；底部账号切换与退出登录（访客隐藏）。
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
        this.findViewById(R.id.entry_account_profile).setOnClickListener(v -> {
            if (!SessionStore.get().isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(this, AccountProfileActivity.class));
        });
        this.findViewById(R.id.entry_connect_service).setOnClickListener(v ->
                this.startActivity(new Intent(this, ConnectServiceActivity.class)));
        this.findViewById(R.id.btn_switch_account).setOnClickListener(v ->
                this.startActivity(new Intent(this, AccountSwitchActivity.class)));
        this.logoutButton = this.findViewById(R.id.btn_logout_account);
        this.logoutButton.setOnClickListener(v -> this.confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 访客只保留“账号资料 / 连接服务”，账号操作全部隐藏
        this.findViewById(R.id.layout_settings_bottom).setVisibility(
                SessionStore.get().isLoggedIn() ? View.VISIBLE : View.GONE);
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
            this.goGuestHome();
        });
    }

    /** 退出后直接回访客态首页，不再经过启动页。 */
    private void goGuestHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intent);
        this.finish();
    }
}
