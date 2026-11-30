package com.feseis.fish.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;
import com.feseis.fish.account.AccountFormat;
import com.feseis.fish.account.AccountNicknameLoader;
import com.feseis.fish.account.AccountSessionManager;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.auth.support.AvatarLoader;
import com.feseis.fish.ui.auth.AuthActivity;
import com.feseis.fish.ui.auth.LoginGate;
import com.feseis.fish.ui.main.HomeActivity;
import com.feseis.fish.ui.settings.AccountAdapter;
import com.feseis.fish.ui.settings.AccountProfileActivity;
import com.feseis.fish.ui.settings.ConnectServiceActivity;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;

/**
 * 账号中心：当前账号资料入口、已登录账号列表、连接服务与退出登录。
 * 账号切换、续期、过期提示统一走 AccountSessionManager，不再由页面各自实现。
 */
public class AccountCenterActivity extends AppCompatActivity implements AccountAdapter.Listener {

    private CircularProgressIndicator progress;
    private TextView avatarView;
    private ImageView avatarImage;
    private TextView nameView;
    private TextView metaView;
    private TextView accountsTitle;
    private TextView serviceView;
    private View logoutButton;
    private LinearLayout accountsContainer;
    private boolean switching;
    private final AccountNicknameLoader nicknameLoader = new AccountNicknameLoader();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_account_center);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.account_center_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.findViewById(R.id.tv_account_center_back).setOnClickListener(v -> this.finish());
        this.avatarView = this.findViewById(R.id.tv_account_center_avatar);
        this.avatarImage = this.findViewById(R.id.iv_account_center_avatar);
        this.nameView = this.findViewById(R.id.tv_account_center_name);
        this.metaView = this.findViewById(R.id.tv_account_center_meta);
        this.accountsTitle = this.findViewById(R.id.tv_account_center_accounts_title);
        this.serviceView = this.findViewById(R.id.tv_account_center_service);
        this.progress = this.findViewById(R.id.progress_account_center);
        this.logoutButton = this.findViewById(R.id.btn_account_center_logout);

        this.findViewById(R.id.entry_account_center_profile).setOnClickListener(v ->
                this.startActivity(new Intent(this, AccountProfileActivity.class)));
        this.findViewById(R.id.entry_account_center_service).setOnClickListener(v ->
                this.startActivity(new Intent(this, ConnectServiceActivity.class)));
        this.logoutButton.setOnClickListener(v -> this.confirmLogout());

        this.accountsContainer = this.findViewById(R.id.ll_account_center_accounts);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.loadAccounts();
    }

    private void loadAccounts() {
        LoginResult session = SessionStore.get().getSession();
        if (session == null) {
            LoginGate.start(this);
            this.finish();
            return;
        }
        List<AccountStore.Account> accounts = AccountStore.list();
        this.renderCurrent(session);
        this.loadAvatar();
        this.renderAccounts(accounts, session.getAccountId());
        this.accountsTitle.setText(this.getString(
                R.string.account_center_accounts_title, accounts.size()));
        String endpoint = AuthEndpoint.get(this);
        this.serviceView.setText(endpoint.isEmpty()
                ? this.getString(R.string.account_center_service_unset) : endpoint);
        this.nicknameLoader.load(() -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            LoginResult now = SessionStore.get().getSession();
            if (now == null) {
                return;
            }
            this.renderCurrent(now);
            this.renderAccounts(AccountStore.list(), now.getAccountId());
        });
    }

    /** 当前账号头像；没有头像时保留手机号文字兜底。 */
    private void loadAvatar() {
        AuthApiProvider.get().getProfile(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null) {
                return;
            }
            String avatarUrl = result.getData().getAvatarUrl();
            if (avatarUrl == null || avatarUrl.isEmpty()) {
                this.avatarImage.setVisibility(View.GONE);
                AvatarLoader.clear(this.avatarImage);
                return;
            }
            this.avatarImage.setVisibility(View.VISIBLE);
            AvatarLoader.load(this, this.avatarImage, avatarUrl);
        });
    }

    /** 账号列表与末尾「添加账号」行同属一张卡片，避免再起一张表单。 */
    private void renderAccounts(List<AccountStore.Account> accounts, String activeId) {
        if (this.accountsContainer == null) {
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        this.accountsContainer.removeAllViews();
        for (AccountStore.Account account : accounts) {
            View row = inflater.inflate(R.layout.item_account_switch,
                    this.accountsContainer, false);
            AccountAdapter.bindAccountRow(row, account, activeId, this);
            this.accountsContainer.addView(row);
        }
        View addRow = inflater.inflate(R.layout.item_account_add,
                this.accountsContainer, false);
        addRow.setOnClickListener(v -> this.onAddClick());
        this.accountsContainer.addView(addRow);
    }

    private void renderCurrent(LoginResult session) {
        AccountStore.Account active = AccountStore.getActive();
        this.avatarView.setText(AccountFormat.avatarLabel(session.getPhone()));
        this.nameView.setText(AccountFormat.displayName(this, active));
        String meta = AccountFormat.maskPhone(session.getPhone());
        if (active != null) {
            meta = AccountFormat.withOccupation(
                    meta, AccountFormat.occupationLabel(this, active));
        }
        this.metaView.setText(meta);
    }

    @Override
    public void onAccountClick(AccountStore.Account account) {
        if (this.switching) {
            return;
        }
        if (account.isExpired()) {
            this.showExpiredDialog(account);
            return;
        }
        LoginResult session = SessionStore.get().getSession();
        if (session != null && account.getAccountId().equals(session.getAccountId())) {
            this.startActivity(new Intent(this, AccountProfileActivity.class));
            return;
        }
        this.setSwitching(true);
        AccountSessionManager.switchTo(this, account, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.setSwitching(false);
            if (result == AccountSessionManager.Result.OK) {
                Toast.makeText(this, R.string.account_switch_success,
                        Toast.LENGTH_SHORT).show();
                this.loadAccounts();
            } else if (result == AccountSessionManager.Result.EXPIRED) {
                this.loadAccounts();
                AccountStore.Account updated = AccountStore.find(account.getAccountId());
                this.showExpiredDialog(updated == null ? account : updated);
            } else {
                Toast.makeText(this, R.string.account_switch_network,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onAddClick() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_ADD_ACCOUNT, true);
        this.startActivity(intent);
    }

    private void showExpiredDialog(AccountStore.Account account) {
        String reason = account.getExpiredReason();
        if (AccountStore.REASON_FROZEN.equals(reason)
                || AccountStore.REASON_CLOSED.equals(reason)) {
            int title = AccountStore.REASON_FROZEN.equals(reason)
                    ? R.string.account_frozen : R.string.account_closed;
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setPositiveButton(R.string.account_switch_ack, null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.account_switch_expired)
                .setPositiveButton(R.string.account_switch_relogin, (dialog, which) ->
                        this.openRelogin(account.getLoginPhone()))
                .setNegativeButton(R.string.account_switch_cancel, null)
                .show();
    }

    private void openRelogin(String phone) {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_ADD_ACCOUNT, true);
        if (phone != null && !phone.isEmpty()) {
            intent.putExtra(AuthActivity.EXTRA_PHONE, phone);
        }
        this.startActivity(intent);
    }

    private void setSwitching(boolean switching) {
        this.switching = switching;
        this.progress.setVisibility(switching ? View.VISIBLE : View.GONE);
        this.logoutButton.setEnabled(!switching);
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

    private void goGuestHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intent);
        this.finish();
    }
}
