package com.feseis.fish.ui.profile;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.ui.address.AddressBookActivity;
import com.feseis.fish.ui.auth.LoginGate;
import com.feseis.fish.ui.auth.RegisterActivity;
import com.feseis.fish.ui.main.HomeActivity;
import com.feseis.fish.ui.settings.AccountProfileActivity;
import com.feseis.fish.ui.settings.SettingsActivity;
import com.feseis.fish.ui.staff.StaffApplyActivity;

/**
 * 我的：共用一套 UI。访客态左上角显示“未登录/点击注册”，点击进入注册；
 * 已登录点击进入账号资料页。消息、扫一扫暂不实现；齿轮进入设置页。
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView nameView = view.findViewById(R.id.tv_profile_name);
        TextView phoneView = view.findViewById(R.id.tv_profile_phone);
        View userBlock = view.findViewById(R.id.layout_profile_user);
        LoginResult session = SessionStore.get().getSession();
        if (session == null) {
            nameView.setText(R.string.profile_guest);
            phoneView.setText(R.string.profile_guest_hint);
            userBlock.setOnClickListener(v -> this.openRegister());
        } else {
            nameView.setText(R.string.profile_default_name);
            phoneView.setText(maskPhone(session.getPhone()));
            userBlock.setClickable(true);
            userBlock.setOnClickListener(v -> this.startActivity(
                    new Intent(requireContext(), AccountProfileActivity.class)));
        }

        view.findViewById(R.id.entry_my_orders).setOnClickListener(v ->
                ((HomeActivity) this.requireActivity()).selectTab(R.id.nav_orders));
        view.findViewById(R.id.entry_become_staff).setOnClickListener(v -> {
            if (!LoginGate.isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(requireContext(), StaffApplyActivity.class));
        });
        view.findViewById(R.id.entry_address_book).setOnClickListener(v -> {
            if (!LoginGate.isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(requireContext(), AddressBookActivity.class));
        });
        view.findViewById(R.id.iv_settings).setOnClickListener(v ->
                this.startActivity(new Intent(requireContext(), SettingsActivity.class)));
        return view;
    }

    /** 访客点头像进注册；服务地址未配置时先连接服务。 */
    private void openRegister() {
        if (AuthEndpoint.get(requireContext()).isEmpty()) {
            LoginGate.start(this);
            return;
        }
        this.startActivity(new Intent(requireContext(), RegisterActivity.class));
    }

    /** 11 位手机号隐藏中间 4 位，其余原样展示。 */
    private static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone == null ? "" : phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
