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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.R;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.logistics.api.StaffRoleSync;
import com.feseis.fish.logistics.store.ShipmentDraftStore;
import com.feseis.fish.ui.auth.LoginActivity;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.HashSet;
import java.util.Set;

/**
 * 账号切换：本地令牌有效时直接切换；access 过期时先按该账号 refresh 续期。
 * 续期失败只标记过期并提示重新登录，账号记录保留在列表中。
 */
public class AccountSwitchActivity extends AppCompatActivity implements AccountAdapter.Listener {

    /** access 有效期 24h，切换判定留 1 小时余量。 */
    private static final long ACCESS_FRESH_MS = 23L * 60 * 60 * 1000;

    private AccountAdapter adapter;
    private CircularProgressIndicator progress;
    private boolean switching;
    private final Set<String> nicknameRequested = new HashSet<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_account_switch);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.account_switch_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.findViewById(R.id.tv_account_switch_back).setOnClickListener(v -> this.finish());
        this.progress = this.findViewById(R.id.progress_account_switch);
        RecyclerView recyclerView = this.findViewById(R.id.rv_accounts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.adapter = new AccountAdapter(this);
        recyclerView.setAdapter(this.adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.loadAccounts();
    }

    private void loadAccounts() {
        // “当前账号”以实时会话为准；会话已失效时不打勾，避免过期账号看起来仍在线
        LoginResult session = SessionStore.get().getSession();
        String currentId = session == null ? "" : session.getAccountId();
        this.adapter.submit(AccountStore.list(), currentId);
        this.loadNicknames();
    }

    /** 昵称缺失时按账号令牌补拉一次；失败静默回退「飞鱼用户 + 尾号」。 */
    private void loadNicknames() {
        for (AccountStore.Account account : AccountStore.list()) {
            if (account.isExpired()) {
                continue;
            }
            String nickname = account.getNickname();
            if (nickname != null && !nickname.isEmpty()) {
                continue;
            }
            String token = account.getAccessToken();
            if (token == null || token.isEmpty()) {
                continue;
            }
            String accountId = account.getAccountId();
            if (!this.nicknameRequested.add(accountId)) {
                continue;
            }
            AuthApiProvider.get().getProfile(token, result -> {
                if (this.isFinishing() || this.isDestroyed()) {
                    return;
                }
                if (!result.isSuccess() || result.getData() == null) {
                    return;
                }
                String value = result.getData().getNickname();
                if (value == null || value.isEmpty()) {
                    return;
                }
                AccountStore.updateNickname(accountId, value);
                LoginResult now = SessionStore.get().getSession();
                this.adapter.submit(AccountStore.list(),
                        now == null ? "" : now.getAccountId());
            });
        }
    }

    @Override
    public void onAccountClick(AccountStore.Account account) {
        if (this.switching) {
            return;
        }
        // 过期判断必须先于当前账号判断，否则当前账号过期时无法重新登录
        if (account.isExpired()) {
            this.showExpiredDialog(account);
            return;
        }
        LoginResult session = SessionStore.get().getSession();
        if (session != null && account.getAccountId().equals(session.getAccountId())) {
            return;
        }
        if (this.isAccessFresh(account)) {
            this.switchTo(account.getAccountId());
            return;
        }
        this.setSwitching(true);
        TokenRefresher.refreshFor(account.getRefreshToken(), account.getAccessToken(),
                (result, reason, accessToken, accessExpiresAt) -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    this.setSwitching(false);
                    if (result == TokenRefresher.RESULT_OK) {
                        AccountStore.updateTokens(account.getAccountId(),
                                accessToken, accessExpiresAt);
                        this.switchTo(account.getAccountId());
                    } else if (result == TokenRefresher.RESULT_EXPIRED) {
                        AccountStore.markExpired(account.getAccountId(), reason);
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
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_ADD_ACCOUNT, true);
        this.startActivity(intent);
    }

    private boolean isAccessFresh(AccountStore.Account account) {
        return account.getAccessToken() != null && !account.getAccessToken().isEmpty()
                && System.currentTimeMillis() - account.getUpdatedAt() < ACCESS_FRESH_MS;
    }

    /**
     * 先同步当前会话，再激活目标账号；切换成功后停留在本页，
     * 首页在下次返回时通过账号比对自行重建。
     */
    private void switchTo(String accountId) {
        LoginResult current = SessionStore.get().getSession();
        if (current != null) {
            AccountStore.syncFromSession(current);
        }
        AccountStore.Account target = AccountStore.find(accountId);
        if (target == null) {
            return;
        }
        AccountStore.activate(accountId);
        TokenRefresher.resetReuseWindow();
        SessionStore.get().save(new LoginResult(target.getAccountId(), target.getPhone(),
                target.getRoles(), target.getAccessToken(), target.getAccessExpiresAt()));
        ShipmentDraftStore.get().clear();
        this.loadAccounts();
        StaffRoleSync.refresh(this, accountId, target.getAccessToken(), this::loadAccounts);
        Toast.makeText(this, R.string.account_switch_success, Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_ADD_ACCOUNT, true);
        if (phone != null && !phone.isEmpty()) {
            intent.putExtra(LoginActivity.EXTRA_PHONE, phone);
        }
        this.startActivity(intent);
    }

    private void setSwitching(boolean switching) {
        this.switching = switching;
        this.progress.setVisibility(switching ? View.VISIBLE : View.GONE);
    }
}
