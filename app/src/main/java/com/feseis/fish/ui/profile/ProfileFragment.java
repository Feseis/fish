package com.feseis.fish.ui.profile;

import com.feseis.fish.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.feseis.fish.account.AccountFormat;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.SessionStore;
import com.feseis.fish.auth.support.AvatarLoader;
import com.feseis.fish.ui.account.AccountCenterActivity;
import com.feseis.fish.ui.address.AddressBookActivity;
import com.feseis.fish.ui.auth.LoginGate;
import com.feseis.fish.ui.main.HomeActivity;
import com.feseis.fish.ui.orders.ClaimListActivity;
import com.feseis.fish.ui.orders.ReceivedOrdersActivity;
import com.feseis.fish.ui.settings.SettingsActivity;
import com.feseis.fish.ui.staff.StaffApplyActivity;

/**
 * 我的：访客态点击用户区进入登录页；已登录点击进入账号中心。
 * 消息、扫一扫暂不实现；齿轮进入设置页。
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
        ImageView avatarImage = view.findViewById(R.id.iv_profile_avatar);
        View userBlock = view.findViewById(R.id.layout_profile_user);
        LoginResult session = SessionStore.get().getSession();
        if (session == null) {
            AvatarLoader.clear(avatarImage);
            nameView.setText(R.string.profile_guest);
            phoneView.setText(R.string.profile_guest_hint);
            userBlock.setOnClickListener(v -> LoginGate.start(this));
        } else {
            AccountStore.Account active = AccountStore.getActive();
            nameView.setText(AccountFormat.displayName(requireContext(), active));
            String phone = AccountFormat.maskPhone(session.getPhone());
            phoneView.setText(active == null ? phone : AccountFormat.withOccupation(
                    phone, AccountFormat.occupationLabel(requireContext(), active)));
            userBlock.setClickable(true);
            userBlock.setOnClickListener(v -> this.startActivity(
                    new Intent(requireContext(), AccountCenterActivity.class)));
            AuthApiProvider.get().getProfile(result -> {
                if (!this.isAdded() || this.getView() == null
                        || !result.isSuccess() || result.getData() == null) {
                    return;
                }
                String avatarUrl = result.getData().getAvatarUrl();
                if (avatarUrl == null || avatarUrl.isEmpty()) {
                    avatarImage.setVisibility(View.GONE);
                    AvatarLoader.clear(avatarImage);
                    return;
                }
                avatarImage.setVisibility(View.VISIBLE);
                AvatarLoader.load(this.requireContext(), avatarImage, avatarUrl);
            });
        }

        view.findViewById(R.id.entry_my_orders).setOnClickListener(v ->
                ((HomeActivity) this.requireActivity()).selectTab(R.id.nav_orders));
        view.findViewById(R.id.entry_my_received).setOnClickListener(v -> {
            if (!LoginGate.isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(requireContext(), ReceivedOrdersActivity.class));
        });
        view.findViewById(R.id.entry_my_claims).setOnClickListener(v -> {
            if (!LoginGate.isLoggedIn()) {
                LoginGate.start(this);
                return;
            }
            this.startActivity(new Intent(requireContext(), ClaimListActivity.class));
        });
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
}
