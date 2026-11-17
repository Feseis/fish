package com.feseis.fish.ui.settings;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.model.ProfileDraft;
import com.feseis.fish.auth.model.UserProfile;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.core.model.AuthError;
import com.feseis.fish.ui.auth.LoginGate;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * 账号资料：查看与编辑当前账号的昵称、真实姓名、性别、生日、邮箱。
 * 手机号与头像只读。
 */
public class AccountProfileActivity extends AppCompatActivity {

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private View scrollView;
    private View loadingView;
    private TextView errorView;
    private View readCard;
    private View editCard;
    private TextView actionView;
    private TextView cancelView;
    private TextView avatarView;
    private TextView phoneView;
    private TextView nicknameView;
    private TextView realNameView;
    private TextView genderView;
    private TextView birthdayView;
    private TextView emailView;
    private TextInputLayout nicknameLayout;
    private TextInputLayout realNameLayout;
    private TextInputLayout emailLayout;
    private TextInputEditText nicknameInput;
    private TextInputEditText realNameInput;
    private TextInputEditText emailInput;
    private MaterialButtonToggleGroup genderGroup;
    private TextView birthdayEditView;

    private UserProfile profile;
    private String birthday = "";
    private boolean editing;
    private boolean saving;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_account_profile);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.account_profile_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.findViewById(R.id.tv_account_profile_back).setOnClickListener(v -> this.finish());
        this.scrollView = this.findViewById(R.id.profile_scroll);
        this.loadingView = this.findViewById(R.id.profile_loading);
        this.errorView = this.findViewById(R.id.tv_profile_error);
        this.readCard = this.findViewById(R.id.layout_profile_read);
        this.editCard = this.findViewById(R.id.layout_profile_edit);
        this.actionView = this.findViewById(R.id.tv_profile_action);
        this.cancelView = this.findViewById(R.id.tv_profile_cancel);
        this.avatarView = this.findViewById(R.id.tv_profile_avatar);
        this.phoneView = this.findViewById(R.id.tv_profile_phone);
        this.nicknameView = this.findViewById(R.id.tv_profile_nickname);
        this.realNameView = this.findViewById(R.id.tv_profile_real_name);
        this.genderView = this.findViewById(R.id.tv_profile_gender);
        this.birthdayView = this.findViewById(R.id.tv_profile_birthday);
        this.emailView = this.findViewById(R.id.tv_profile_email);
        this.nicknameLayout = this.findViewById(R.id.til_profile_nickname);
        this.realNameLayout = this.findViewById(R.id.til_profile_real_name);
        this.emailLayout = this.findViewById(R.id.til_profile_email);
        this.nicknameInput = this.findViewById(R.id.et_profile_nickname);
        this.realNameInput = this.findViewById(R.id.et_profile_real_name);
        this.emailInput = this.findViewById(R.id.et_profile_email);
        this.genderGroup = this.findViewById(R.id.group_profile_gender);
        this.birthdayEditView = this.findViewById(R.id.tv_profile_birthday_edit);

        this.errorView.setOnClickListener(v -> this.loadProfile());
        this.actionView.setOnClickListener(v -> this.onAction());
        this.cancelView.setOnClickListener(v -> this.cancelEdit());
        this.birthdayEditView.setOnClickListener(v -> this.pickBirthday());

        if (!SessionStore.get().isLoggedIn()) {
            LoginGate.start(this);
            this.finish();
            return;
        }
        this.loadProfile();
    }

    private void loadProfile() {
        this.loadingView.setVisibility(View.VISIBLE);
        this.scrollView.setVisibility(View.GONE);
        this.errorView.setVisibility(View.GONE);
        this.actionView.setVisibility(View.GONE);
        this.cancelView.setVisibility(View.GONE);
        AuthApiProvider.get().getProfile(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.loadingView.setVisibility(View.GONE);
            if (!result.isSuccess() || result.getData() == null) {
                this.errorView.setText(this.failureText(result.getError()));
                this.errorView.setVisibility(View.VISIBLE);
                return;
            }
            this.render(result.getData());
        });
    }

    private void render(UserProfile data) {
        this.profile = data;
        this.editing = false;
        if (SessionStore.get().getSession() != null) {
            AccountStore.updateNickname(
                    SessionStore.get().getSession().getAccountId(), data.getNickname());
        }
        this.avatarView.setText(label(data.getPhone()));
        this.phoneView.setText(this.value(data.getPhone()));
        this.nicknameView.setText(this.value(data.getNickname()));
        this.realNameView.setText(this.value(data.getRealName()));
        this.genderView.setText(this.genderText(data.getGender()));
        this.birthdayView.setText(this.value(data.getBirthday()));
        this.emailView.setText(this.value(data.getEmail()));

        this.nicknameInput.setText(data.getNickname());
        this.realNameInput.setText(data.getRealName());
        this.emailInput.setText(data.getEmail());
        this.birthday = data.getBirthday() == null ? "" : data.getBirthday();
        this.birthdayEditView.setText(this.value(this.birthday));
        this.checkGender(data.getGender());

        this.readCard.setVisibility(View.VISIBLE);
        this.editCard.setVisibility(View.GONE);
        this.actionView.setText(R.string.profile_action_edit);
        this.actionView.setEnabled(true);
        this.actionView.setVisibility(View.VISIBLE);
        this.cancelView.setVisibility(View.GONE);
        this.scrollView.setVisibility(View.VISIBLE);
    }

    private void onAction() {
        if (this.saving || this.profile == null) {
            return;
        }
        if (this.editing) {
            this.save();
        } else {
            this.enterEdit();
        }
    }

    private void enterEdit() {
        this.editing = true;
        this.clearFieldErrors();
        this.nicknameInput.setText(this.profile.getNickname());
        this.realNameInput.setText(this.profile.getRealName());
        this.emailInput.setText(this.profile.getEmail());
        this.birthday = this.profile.getBirthday() == null ? "" : this.profile.getBirthday();
        this.birthdayEditView.setText(this.value(this.birthday));
        this.checkGender(this.profile.getGender());
        this.readCard.setVisibility(View.GONE);
        this.editCard.setVisibility(View.VISIBLE);
        this.actionView.setText(R.string.profile_action_save);
        this.cancelView.setVisibility(View.VISIBLE);
    }

    private void cancelEdit() {
        if (this.saving || this.profile == null) {
            return;
        }
        this.render(this.profile);
    }

    private void save() {
        this.clearFieldErrors();
        String nickname = this.text(this.nicknameInput);
        String realName = this.text(this.realNameInput);
        String email = this.text(this.emailInput);
        if (!this.validateLength(nickname, this.nicknameLayout)
                || !this.validateLength(realName, this.realNameLayout)
                || !this.validateEmail(email)) {
            return;
        }
        if (!this.birthday.isEmpty() && this.birthday.compareTo(this.today()) > 0) {
            Snackbar.make(this.scrollView, R.string.profile_birthday_future,
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        this.setSaving(true);
        ProfileDraft draft = new ProfileDraft(realName, nickname, this.selectedGender(),
                this.birthday, email);
        AuthApiProvider.get().updateProfile(draft, result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.setSaving(false);
            if (!result.isSuccess() || result.getData() == null) {
                String message = result.getError() == null || result.getError().getMessage() == null
                        ? "" : result.getError().getMessage();
                Snackbar.make(this.scrollView,
                        this.getString(R.string.profile_save_failed, message),
                        Snackbar.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.profile_save_success, Toast.LENGTH_SHORT).show();
            this.render(result.getData());
        });
    }

    private void setSaving(boolean saving) {
        this.saving = saving;
        this.actionView.setEnabled(!saving);
        this.actionView.setText(saving
                ? R.string.profile_action_saving : R.string.profile_action_save);
        this.cancelView.setEnabled(!saving);
        this.nicknameInput.setEnabled(!saving);
        this.realNameInput.setEnabled(!saving);
        this.emailInput.setEnabled(!saving);
        this.birthdayEditView.setEnabled(!saving);
        for (int i = 0; i < this.genderGroup.getChildCount(); i++) {
            this.genderGroup.getChildAt(i).setEnabled(!saving);
        }
    }

    private void pickBirthday() {
        if (this.saving) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        if (!this.birthday.isEmpty()) {
            SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.CHINA);
            format.setLenient(false);
            try {
                Date date = format.parse(this.birthday);
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (ParseException ignored) {
                // 历史值格式异常时从今天开始选
            }
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    this.birthday = String.format(Locale.CHINA, "%04d-%02d-%02d",
                            year, month + 1, day);
                    this.birthdayEditView.setText(this.birthday);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.setButton(DialogInterface.BUTTON_NEUTRAL,
                this.getString(R.string.profile_birthday_clear),
                (d, which) -> {
                    this.birthday = "";
                    this.birthdayEditView.setText(R.string.profile_empty_value);
                });
        dialog.show();
    }

    private void checkGender(int gender) {
        if (gender == 1) {
            this.genderGroup.check(R.id.btn_gender_male);
        } else if (gender == 2) {
            this.genderGroup.check(R.id.btn_gender_female);
        } else {
            this.genderGroup.check(R.id.btn_gender_unset);
        }
    }

    private int selectedGender() {
        int checked = this.genderGroup.getCheckedButtonId();
        if (checked == R.id.btn_gender_male) {
            return 1;
        }
        if (checked == R.id.btn_gender_female) {
            return 2;
        }
        return 0;
    }

    private boolean validateLength(String value, TextInputLayout layout) {
        if (value.length() > 32) {
            layout.setError(this.getString(R.string.profile_input_too_long));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private boolean validateEmail(String email) {
        if (email.isEmpty()) {
            this.emailLayout.setError(null);
            return true;
        }
        if (email.length() > 64) {
            this.emailLayout.setError(this.getString(R.string.profile_email_too_long));
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            this.emailLayout.setError(this.getString(R.string.profile_email_invalid));
            return false;
        }
        this.emailLayout.setError(null);
        return true;
    }

    private void clearFieldErrors() {
        this.nicknameLayout.setError(null);
        this.realNameLayout.setError(null);
        this.emailLayout.setError(null);
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private String today() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.CHINA).format(new Date());
    }

    private String failureText(AuthError error) {
        if (error != null && error.getMessage() != null && !error.getMessage().isEmpty()) {
            return error.getMessage();
        }
        return this.getString(R.string.profile_load_failed);
    }

    private String value(String text) {
        return text == null || text.isEmpty()
                ? this.getString(R.string.profile_empty_value) : text;
    }

    private String genderText(int gender) {
        if (gender == 1) {
            return this.getString(R.string.profile_gender_male);
        }
        if (gender == 2) {
            return this.getString(R.string.profile_gender_female);
        }
        return this.getString(R.string.profile_empty_value);
    }

    /** 头像暂无上传能力，用手机号后两位作为占位文字。 */
    private static String label(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "鱼";
        }
        return phone.length() >= 2 ? phone.substring(phone.length() - 2) : phone;
    }
}
