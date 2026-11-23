package com.feseis.fish.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.R;
import com.feseis.fish.account.AccountNicknameLoader;
import com.feseis.fish.account.AccountSessionManager;
import com.feseis.fish.auth.api.AuthApi;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.ui.settings.AccountAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 认证页：登录、注册、重置密码三态同页。
 * 登录态下在表单上方展示本地已登录账号，点击直接切换。
 */
public class AuthActivity extends AppCompatActivity {

    /** 添加账号模式：登录/注册成功只入列表，不切换当前会话。 */
    public static final String EXTRA_ADD_ACCOUNT = "extra_add_account";
    public static final String EXTRA_PHONE = "extra_phone";

    private static final int MODE_LOGIN = 0;
    private static final int MODE_REGISTER = 1;
    private static final int MODE_RESET = 2;
    private static final String KEY_MODE = "auth_mode";

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern CODE_PATTERN = Pattern.compile("^\\d{6}$");
    private static final int COUNTDOWN_SECONDS = 60;
    private static final int PASSWORD_MAX_LENGTH = 64;

    private View rootView;
    private TextView titleView;
    private TextView subtitleView;
    private View savedAccountsCard;
    private RecyclerView savedAccountsList;
    private TextView savedAccountsTitle;
    private CircularProgressIndicator savedAccountsProgress;
    private AccountAdapter savedAccountsAdapter;
    private MaterialButtonToggleGroup modeGroup;
    private TextInputLayout phoneLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputLayout codeLayout;
    private TextInputEditText phoneInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;
    private TextInputEditText codeInput;
    private View codeSection;
    private MaterialButton sendCodeButton;
    private MaterialButton submitButton;
    private CircularProgressIndicator progress;
    private TextView forgotView;
    private TextView switchView;
    private View agreementView;

    private AuthApi authApi;
    private int mode = MODE_LOGIN;
    private boolean addAccount;
    private boolean submitting;
    private boolean savedAccountsBusy;
    private int remainingSeconds;
    private boolean countdownRunning;
    private final AccountNicknameLoader nicknameLoader = new AccountNicknameLoader();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            AuthActivity.this.remainingSeconds--;
            if (AuthActivity.this.remainingSeconds <= 0) {
                AuthActivity.this.stopCountdown();
                return;
            }
            AuthActivity.this.updateSendCodeText();
            AuthActivity.this.handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(this.findViewById(R.id.auth_root),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.authApi = AuthApiProvider.get();
        this.addAccount = this.getIntent().getBooleanExtra(EXTRA_ADD_ACCOUNT, false);
        // 已有会话时不再展示认证表单（处理系统恢复出的旧页面）
        if (!this.addAccount && SessionStore.get().isLoggedIn()) {
            this.setResult(RESULT_OK);
            this.finish();
            return;
        }
        if (savedInstanceState != null) {
            int savedMode = savedInstanceState.getInt(KEY_MODE, MODE_LOGIN);
            this.mode = savedMode >= MODE_LOGIN && savedMode <= MODE_RESET
                    ? savedMode : MODE_LOGIN;
        }

        this.bindViews();
        this.setupSavedAccounts();
        this.setupModeGroup();
        this.setupInputs();
        this.setupSendCode();
        this.setupSubmit();
        this.setupSwitchMode();
        this.setupBack();
        this.applyInitialPhone();
        this.renderMode();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_MODE, this.mode);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // 视图状态恢复后再对齐一次登录方式与字段显隐
        this.renderMode();
    }

    @Override
    protected void onDestroy() {
        this.handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void bindViews() {
        this.rootView = this.findViewById(R.id.auth_root);
        this.titleView = this.findViewById(R.id.tv_title);
        this.subtitleView = this.findViewById(R.id.tv_subtitle);
        this.savedAccountsCard = this.findViewById(R.id.card_saved_accounts);
        this.savedAccountsList = this.findViewById(R.id.rv_login_accounts);
        this.savedAccountsTitle = this.findViewById(R.id.tv_saved_accounts_title);
        this.savedAccountsProgress = this.findViewById(R.id.progress_saved_accounts);
        this.modeGroup = this.findViewById(R.id.mode_group);
        this.phoneLayout = this.findViewById(R.id.til_phone);
        this.passwordLayout = this.findViewById(R.id.til_password);
        this.confirmLayout = this.findViewById(R.id.til_confirm);
        this.codeLayout = this.findViewById(R.id.til_code);
        this.phoneInput = this.findViewById(R.id.et_phone);
        this.passwordInput = this.findViewById(R.id.et_password);
        this.confirmInput = this.findViewById(R.id.et_confirm);
        this.codeInput = this.findViewById(R.id.et_code);
        this.codeSection = this.findViewById(R.id.code_section);
        this.sendCodeButton = this.findViewById(R.id.btn_send_code);
        this.submitButton = this.findViewById(R.id.btn_auth_submit);
        this.progress = this.findViewById(R.id.progress_auth);
        this.forgotView = this.findViewById(R.id.tv_auth_forgot);
        this.switchView = this.findViewById(R.id.tv_auth_switch);
        this.agreementView = this.findViewById(R.id.tv_agreement);
    }

    private void setupSavedAccounts() {
        this.savedAccountsAdapter = new AccountAdapter(new AccountAdapter.Listener() {
            @Override
            public void onAccountClick(AccountStore.Account account) {
                AuthActivity.this.onSavedAccountClick(account);
            }

            @Override
            public void onAddClick() {
                // 认证页只展示已保存账号，不提供添加入口
            }
        });
        this.savedAccountsAdapter.setShowAdd(false);
        this.savedAccountsList.setLayoutManager(new LinearLayoutManager(this));
        this.savedAccountsList.setAdapter(this.savedAccountsAdapter);
        this.savedAccountsList.setNestedScrollingEnabled(false);
        this.reloadSavedAccounts();
        if (!this.addAccount) {
            this.nicknameLoader.load(() -> {
                if (this.isFinishing() || this.isDestroyed()) {
                    return;
                }
                this.reloadSavedAccounts();
            });
        }
    }

    private void setupModeGroup() {
        this.modeGroup.check(R.id.tab_password);
        this.modeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            this.clearErrors();
            this.updateSections();
        });
    }

    private void setupInputs() {
        this.clearErrorOnInput(this.phoneInput, this.phoneLayout);
        this.clearErrorOnInput(this.passwordInput, this.passwordLayout);
        this.clearErrorOnInput(this.confirmInput, this.confirmLayout);
        this.clearErrorOnInput(this.codeInput, this.codeLayout);
    }

    private void clearErrorOnInput(TextInputEditText input, TextInputLayout layout) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupSendCode() {
        this.sendCodeButton.setOnClickListener(v -> {
            if (this.countdownRunning || this.submitting) {
                return;
            }
            if (!this.isPhoneValid()) {
                this.phoneLayout.setError(this.getString(R.string.login_phone_invalid));
                return;
            }
            this.sendCodeButton.setEnabled(false);
            this.authApi.getSmsCode(this.phone(), result -> {
                if (this.isFinishing() || this.isDestroyed()) {
                    return;
                }
                if (result.isSuccess()) {
                    Toast.makeText(this, R.string.login_code_sent, Toast.LENGTH_SHORT).show();
                    this.startCountdown();
                } else {
                    this.sendCodeButton.setEnabled(true);
                    this.showAuthError(result.getError());
                }
            });
        });
    }

    private void setupSubmit() {
        this.submitButton.setOnClickListener(v -> {
            if (this.submitting || this.savedAccountsBusy) {
                return;
            }
            this.clearErrors();
            if (!this.validateForSubmit()) {
                return;
            }
            if (this.mode == MODE_REGISTER) {
                this.submitRegister();
            } else if (this.mode == MODE_RESET) {
                this.submitReset();
            } else {
                this.submitLogin();
            }
        });
    }

    private void setupSwitchMode() {
        this.switchView.setOnClickListener(v -> this.switchToMode(
                this.mode == MODE_LOGIN ? MODE_REGISTER : MODE_LOGIN));
        this.forgotView.setOnClickListener(v -> this.switchToMode(MODE_RESET));
    }

    private void setupBack() {
        this.getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (submitting || savedAccountsBusy) {
                    return;
                }
                if (mode != MODE_LOGIN) {
                    switchToMode(MODE_LOGIN);
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    private void applyInitialPhone() {
        String phone = this.getIntent().getStringExtra(EXTRA_PHONE);
        if (phone != null && !phone.isEmpty()) {
            this.phoneInput.setText(phone);
        }
    }

    private void switchToMode(int newMode) {
        if (this.submitting || this.savedAccountsBusy || this.mode == newMode) {
            return;
        }
        this.mode = newMode;
        this.clearErrors();
        this.codeInput.setText("");
        this.passwordInput.setText("");
        this.confirmInput.setText("");
        this.renderMode();
    }

    private void renderMode() {
        this.titleView.setText(this.titleText());
        this.subtitleView.setText(this.subtitleText());
        this.modeGroup.setVisibility(this.mode == MODE_LOGIN ? View.VISIBLE : View.GONE);
        this.forgotView.setVisibility(this.mode == MODE_LOGIN ? View.VISIBLE : View.GONE);
        this.agreementView.setVisibility(this.mode == MODE_LOGIN ? View.VISIBLE : View.GONE);
        this.passwordLayout.setHint(this.getString(this.passwordHint()));
        this.passwordLayout.setHelperText(this.mode == MODE_REGISTER
                ? this.getString(R.string.register_password_rule) : null);
        this.confirmLayout.setHint(this.getString(this.mode == MODE_RESET
                ? R.string.forgot_password_confirm_hint : R.string.register_confirm_hint));
        this.submitButton.setText(this.submitText());
        this.switchView.setText(this.switchText());
        this.updateSections();
        this.reloadSavedAccounts();
    }

    private void updateSections() {
        boolean login = this.mode == MODE_LOGIN;
        boolean passwordMode = this.modeGroup.getCheckedButtonId() == R.id.tab_password;
        this.passwordLayout.setVisibility(!login || passwordMode ? View.VISIBLE : View.GONE);
        this.codeSection.setVisibility(!login || !passwordMode ? View.VISIBLE : View.GONE);
        this.confirmLayout.setVisibility(login ? View.GONE : View.VISIBLE);
    }

    private int titleText() {
        if (this.mode == MODE_REGISTER) {
            return R.string.register_title;
        }
        if (this.mode == MODE_RESET) {
            return R.string.forgot_password_title;
        }
        return R.string.app_name;
    }

    private int subtitleText() {
        if (this.mode == MODE_REGISTER) {
            return R.string.register_subtitle;
        }
        if (this.mode == MODE_RESET) {
            return R.string.forgot_password_subtitle;
        }
        return R.string.login_subtitle;
    }

    private int passwordHint() {
        if (this.mode == MODE_REGISTER) {
            return R.string.register_password_hint;
        }
        if (this.mode == MODE_RESET) {
            return R.string.forgot_password_new_hint;
        }
        return R.string.login_password_hint;
    }

    private int submitText() {
        if (this.mode == MODE_REGISTER) {
            return R.string.register_action;
        }
        if (this.mode == MODE_RESET) {
            return R.string.forgot_password_submit;
        }
        return R.string.login_action;
    }

    private int submittingText() {
        if (this.mode == MODE_REGISTER) {
            return R.string.register_submitting;
        }
        if (this.mode == MODE_RESET) {
            return R.string.forgot_password_submitting;
        }
        return R.string.login_submitting;
    }

    private int switchText() {
        if (this.mode == MODE_REGISTER) {
            return R.string.auth_switch_to_login_from_register;
        }
        if (this.mode == MODE_RESET) {
            return R.string.auth_switch_to_login_from_reset;
        }
        return R.string.auth_switch_to_register;
    }

    private void reloadSavedAccounts() {
        List<AccountStore.Account> accounts = AccountStore.list();
        boolean visible = this.mode == MODE_LOGIN && !this.addAccount && !accounts.isEmpty();
        this.savedAccountsCard.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (accounts.isEmpty()) {
            this.savedAccountsAdapter.submit(Collections.emptyList(), "");
            return;
        }
        LoginResult session = SessionStore.get().getSession();
        this.savedAccountsAdapter.submit(accounts,
                session == null ? "" : session.getAccountId());
        this.savedAccountsTitle.setText(this.getString(
                R.string.login_saved_accounts_title, accounts.size()));
    }

    private void onSavedAccountClick(AccountStore.Account account) {
        if (this.submitting || this.savedAccountsBusy) {
            return;
        }
        if (account.isExpired()) {
            this.showExpiredAccount(account);
            return;
        }
        this.setSavedAccountsBusy(true);
        AccountSessionManager.switchTo(this, account, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.setSavedAccountsBusy(false);
            if (result == AccountSessionManager.Result.OK) {
                this.setResult(RESULT_OK);
                this.finish();
            } else if (result == AccountSessionManager.Result.EXPIRED) {
                this.reloadSavedAccounts();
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
                .setPositiveButton(R.string.account_switch_relogin, (dialog, which) ->
                        this.prefillRelogin(account))
                .setNegativeButton(R.string.account_switch_cancel, null)
                .show();
    }

    /** 过期账号重新登录：回到登录态，手机号预填并聚焦密码。 */
    private void prefillRelogin(AccountStore.Account account) {
        this.switchToMode(MODE_LOGIN);
        String phone = account.getLoginPhone();
        if (phone != null && !phone.isEmpty()) {
            this.phoneInput.setText(phone);
            this.phoneInput.setSelection(phone.length());
        }
        this.modeGroup.check(R.id.tab_password);
        this.passwordInput.requestFocus();
    }

    private boolean validateForSubmit() {
        if (!this.isPhoneValid()) {
            this.phoneLayout.setError(this.getString(R.string.login_phone_invalid));
            return false;
        }
        if (this.mode == MODE_LOGIN && this.isSmsMode()) {
            return this.validateCode();
        }
        if (this.mode == MODE_LOGIN) {
            return this.validatePassword(R.string.login_password_too_long);
        }
        if (!this.validateCode()) {
            return false;
        }
        int tooLong = this.mode == MODE_RESET
                ? R.string.forgot_password_password_invalid
                : R.string.register_password_invalid;
        if (!this.validatePassword(tooLong)) {
            return false;
        }
        if (!this.password().equals(this.raw(this.confirmInput))) {
            this.confirmLayout.setError(this.getString(this.mode == MODE_RESET
                    ? R.string.forgot_password_confirm_mismatch
                    : R.string.register_confirm_mismatch));
            return false;
        }
        return true;
    }

    private boolean validateCode() {
        if (!CODE_PATTERN.matcher(this.text(this.codeInput)).matches()) {
            this.codeLayout.setError(this.getString(R.string.login_code_invalid));
            return false;
        }
        return true;
    }

    private boolean validatePassword(int tooLongRes) {
        String password = this.password();
        if (password.isEmpty()) {
            this.passwordLayout.setError(this.getString(R.string.login_password_empty));
            return false;
        }
        if (password.length() > PASSWORD_MAX_LENGTH) {
            this.passwordLayout.setError(this.getString(tooLongRes));
            return false;
        }
        return true;
    }

    private void submitLogin() {
        boolean smsMode = this.isSmsMode();
        String phone = this.phone();
        String password = this.password();
        String code = this.text(this.codeInput);
        this.setSubmitting(true);
        ApiCallback<LoginResult> callback = result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.setSubmitting(false);
            if (result.isSuccess()) {
                this.onAuthenticated(result.getData(), phone);
            } else {
                this.showAuthError(result.getError());
            }
        };
        if (smsMode) {
            this.authApi.loginBySms(phone, code, callback);
        } else {
            this.authApi.loginByPassword(phone, password, callback);
        }
    }

    private void submitRegister() {
        String phone = this.phone();
        this.setSubmitting(true);
        this.authApi.register(phone, this.text(this.codeInput), this.password(),
                this.raw(this.confirmInput), result -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    this.setSubmitting(false);
                    if (result.isSuccess()) {
                        this.onAuthenticated(result.getData(), phone);
                    } else {
                        this.showAuthError(result.getError());
                    }
                });
    }

    private void submitReset() {
        String phone = this.phone();
        this.setSubmitting(true);
        this.authApi.resetPassword(phone, this.text(this.codeInput), this.password(),
                result -> {
                    if (this.isFinishing() || this.isDestroyed()) {
                        return;
                    }
                    this.setSubmitting(false);
                    if (!result.isSuccess()) {
                        this.showAuthError(result.getError());
                        return;
                    }
                    Toast.makeText(this, R.string.forgot_password_success,
                            Toast.LENGTH_LONG).show();
                    this.switchToMode(MODE_LOGIN);
                });
    }

    /** 登录/注册成功后的统一收尾。 */
    private void onAuthenticated(LoginResult login, String phone) {
        if (this.addAccount) {
            AccountSessionManager.applyAddAccount(this, login, phone);
            Toast.makeText(this, R.string.account_switch_add_success,
                    Toast.LENGTH_SHORT).show();
        } else {
            AccountSessionManager.applyLogin(this, login, phone);
            Toast.makeText(this, this.mode == MODE_REGISTER
                    ? R.string.register_success : R.string.login_success,
                    Toast.LENGTH_SHORT).show();
        }
        this.setResult(RESULT_OK);
        this.finish();
    }

    private void showAuthError(AuthError error) {
        if (error == null) {
            return;
        }
        String code = error.getCode();
        String message = error.getMessage() == null ? "" : error.getMessage();
        if (AuthError.PWD_WRONG.equals(code)) {
            this.passwordLayout.setError(message);
            return;
        }
        if (AuthError.SMS_WRONG.equals(code) || AuthError.SMS_EXPIRED.equals(code)) {
            this.codeLayout.setError(message);
            return;
        }
        if (AuthError.NO_ACCOUNT.equals(code) || AuthError.PHONE_EXISTS.equals(code)) {
            this.phoneLayout.setError(message);
            return;
        }
        if (AuthError.INVALID_PARAM.equals(code) && this.mode == MODE_REGISTER) {
            this.confirmLayout.setError(message);
            return;
        }
        Snackbar.make(this.rootView, message, Snackbar.LENGTH_SHORT).show();
    }

    private void setSubmitting(boolean submitting) {
        this.submitting = submitting;
        this.submitButton.setEnabled(!submitting);
        this.submitButton.setText(submitting ? this.submittingText() : this.submitText());
        this.progress.setVisibility(submitting ? View.VISIBLE : View.GONE);
        this.sendCodeButton.setEnabled(!submitting && !this.countdownRunning);
        this.phoneInput.setEnabled(!submitting);
        this.passwordInput.setEnabled(!submitting);
        this.confirmInput.setEnabled(!submitting);
        this.codeInput.setEnabled(!submitting);
        this.switchView.setEnabled(!submitting);
        this.forgotView.setEnabled(!submitting);
        for (int i = 0; i < this.modeGroup.getChildCount(); i++) {
            this.modeGroup.getChildAt(i).setEnabled(!submitting);
        }
    }

    private void setSavedAccountsBusy(boolean busy) {
        this.savedAccountsBusy = busy;
        this.savedAccountsList.setAlpha(busy ? 0.5f : 1f);
        this.savedAccountsProgress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void startCountdown() {
        this.remainingSeconds = COUNTDOWN_SECONDS;
        this.countdownRunning = true;
        this.sendCodeButton.setEnabled(false);
        this.updateSendCodeText();
        this.handler.postDelayed(this.countdownRunnable, 1000L);
    }

    private void stopCountdown() {
        this.countdownRunning = false;
        this.handler.removeCallbacks(this.countdownRunnable);
        this.sendCodeButton.setEnabled(true);
        this.sendCodeButton.setText(R.string.login_send_code);
    }

    private void updateSendCodeText() {
        this.sendCodeButton.setText(this.getString(
                R.string.login_send_code_countdown, this.remainingSeconds));
    }

    private void clearErrors() {
        this.phoneLayout.setError(null);
        this.passwordLayout.setError(null);
        this.confirmLayout.setError(null);
        this.codeLayout.setError(null);
    }

    private boolean isSmsMode() {
        return this.modeGroup.getCheckedButtonId() == R.id.tab_code;
    }

    private String phone() {
        return this.text(this.phoneInput);
    }

    private String password() {
        return this.raw(this.passwordInput);
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private String raw(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private boolean isPhoneValid() {
        return PHONE_PATTERN.matcher(this.phone()).matches();
    }
}
