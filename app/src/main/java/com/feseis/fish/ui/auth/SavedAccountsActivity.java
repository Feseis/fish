package com.feseis.fish.ui.auth;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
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

import com.feseis.fish.account.AccountNicknameLoader;
import com.feseis.fish.account.AccountSessionManager;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.ui.settings.AccountAdapter;

import java.util.Collections;
import java.util.List;

/**
 * 已登录账号独立页：登录页只保留入口，账号列表与切换集中在这里。
 */
public class SavedAccountsActivity extends AppCompatActivity {

    public static final int RESULT_RELOGIN = 1001;
    public static final String EXTRA_PHONE = "extra_phone";

    private RecyclerView listView;
    private TextView emptyView;
    private AccountAdapter adapter;
    private final AccountNicknameLoader nicknameLoader = new AccountNicknameLoader();
    private boolean switching;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_saved_accounts);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.saved_accounts_root), (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    int pad = Math.round(20 * this.getResources().getDisplayMetrics().density);
                    v.setPadding(bars.left + pad, bars.top + pad,
                            bars.right + pad, bars.bottom + pad);
                    return insets;
                });

        this.findViewById(R.id.tv_saved_accounts_back).setOnClickListener(v -> this.finish());
        this.listView = this.findViewById(R.id.rv_saved_accounts);
        this.emptyView = this.findViewById(R.id.tv_saved_accounts_empty);
        this.setupList();
        this.reload();
        this.nicknameLoader.load(this, () -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.reload();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.adapter != null) {
            this.reload();
        }
    }

    private void setupList() {
        this.adapter = new AccountAdapter(new AccountAdapter.Listener() {
            @Override
            public void onAccountClick(AccountStore.Account account) {
                SavedAccountsActivity.this.onAccountClick(account);
            }

            @Override
            public void onAddClick() {
                // 独立页只负责切换，不提供添加账号
            }
        });
        this.adapter.setShowAdd(false);
        this.listView.setLayoutManager(new LinearLayoutManager(this));
        this.listView.setAdapter(this.adapter);
    }

    private void reload() {
        List<AccountStore.Account> accounts = AccountStore.list();
        boolean empty = accounts.isEmpty();
        this.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        this.listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        LoginResult session = SessionStore.get().getSession();
        this.adapter.submit(empty ? Collections.emptyList() : accounts,
                session == null ? "" : session.getAccountId());
    }

    private void onAccountClick(AccountStore.Account account) {
        if (this.switching) {
            return;
        }
        if (account.isExpired()) {
            this.showExpiredAccount(account);
            return;
        }
        this.switching = true;
        AccountSessionManager.switchTo(this, account, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.switching = false;
            if (result == AccountSessionManager.Result.OK) {
                this.setResult(RESULT_OK);
                this.finish();
            } else if (result == AccountSessionManager.Result.EXPIRED) {
                this.reload();
                AccountStore.Account updated = AccountStore.find(account.getAccountId());
                this.showExpiredAccount(updated == null ? account : updated);
            } else {
                Toast.makeText(this, R.string.account_switch_network,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showExpiredAccount(AccountStore.Account account) {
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
                .setPositiveButton(R.string.account_switch_relogin, (dialog, which) -> {
                    Intent result = new Intent();
                    result.putExtra(EXTRA_PHONE, account.getLoginPhone());
                    this.setResult(RESULT_RELOGIN, result);
                    this.finish();
                })
                .setNegativeButton(R.string.account_switch_cancel, null)
                .show();
    }
}
