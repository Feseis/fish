package com.feseis.fish.ui.settings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.feseis.fish.R;
import com.feseis.fish.auth.store.AccountStore;

import java.util.ArrayList;
import java.util.List;

/**
 * 账号切换列表：账号行 + 末尾添加账号行。当前账号打勾，过期账号置灰并显示提示。
 */
public class AccountAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_ACCOUNT = 0;
    private static final int TYPE_ADD = 1;
    private static final int[] AVATAR_COLORS = {
            0xFF5B8DEF, 0xFF18A058, 0xFFB76E00, 0xFF7C4DFF, 0xFFD03050
    };

    public interface Listener {
        void onAccountClick(AccountStore.Account account);

        void onAddClick();
    }

    private final Listener listener;
    private final List<AccountStore.Account> accounts = new ArrayList<>();
    private String activeId = "";

    public AccountAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<AccountStore.Account> data, String activeId) {
        this.accounts.clear();
        this.accounts.addAll(data);
        this.activeId = activeId == null ? "" : activeId;
        this.notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return position == this.accounts.size() ? TYPE_ADD : TYPE_ACCOUNT;
    }

    @Override
    public int getItemCount() {
        return this.accounts.size() + 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_ADD) {
            return new AddHolder(inflater.inflate(R.layout.item_account_add, parent, false));
        }
        return new AccountHolder(inflater.inflate(R.layout.item_account_switch, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AddHolder) {
            holder.itemView.setOnClickListener(v -> this.listener.onAddClick());
            return;
        }
        AccountStore.Account account = this.accounts.get(position);
        AccountHolder accountHolder = (AccountHolder) holder;
        accountHolder.avatar.setText(label(account.getPhone()));
        int color = AVATAR_COLORS[(account.getAccountId().hashCode() & 0x7fffffff)
                % AVATAR_COLORS.length];
        accountHolder.avatar.setBackgroundTintList(ColorStateList.valueOf(color));
        accountHolder.nickname.setText(nicknameWithOccupation(
                accountHolder.nickname.getContext(), account));
        accountHolder.phone.setText(account.getPhone() == null ? "" : account.getPhone());
        accountHolder.status.setText(statusText(account));
        accountHolder.status.setVisibility(account.isExpired() ? View.VISIBLE : View.GONE);
        accountHolder.check.setVisibility(account.getAccountId().equals(this.activeId)
                ? View.VISIBLE : View.GONE);
        holder.itemView.setAlpha(account.isExpired() ? 0.55f : 1f);
        holder.itemView.setOnClickListener(v -> this.listener.onAccountClick(account));
    }

    /** 昵称后追加淡灰色小号职业标签；昵称缺失时用「飞鱼用户 + 手机尾号」。 */
    private static CharSequence nicknameWithOccupation(Context context,
                                                       AccountStore.Account account) {
        String name = displayName(context, account);
        String occupation = occupationLabel(context, account);
        SpannableStringBuilder builder = new SpannableStringBuilder(name)
                .append("  ")
                .append(occupation);
        int start = name.length();
        int end = builder.length();
        builder.setSpan(new RelativeSizeSpan(0.75f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        builder.setSpan(new ForegroundColorSpan(
                        ContextCompat.getColor(context, R.color.fish_text_muted)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return builder;
    }

    private static String displayName(Context context, AccountStore.Account account) {
        String nickname = account.getNickname();
        if (nickname != null && !nickname.isEmpty()) {
            return nickname;
        }
        String phone = account.getPhone();
        String suffix = phone != null && phone.length() >= 2
                ? phone.substring(phone.length() - 2) : "";
        return context.getString(R.string.profile_default_name) + suffix;
    }

    /** auth 角色不含物流员工显示普通；含 2 时按本地缓存的具体岗位显示。 */
    private static String occupationLabel(Context context, AccountStore.Account account) {
        if (!account.getRoles().contains(2)) {
            return context.getString(R.string.occupation_normal);
        }
        switch (account.getStaffRole()) {
            case 1:
                return context.getString(R.string.occupation_courier);
            case 2:
                return context.getString(R.string.occupation_service);
            case 3:
                return context.getString(R.string.occupation_driver);
            default:
                return context.getString(R.string.occupation_staff);
        }
    }

    /** 失效原因文案：过期、冻结、注销分别提示。 */
    private static int statusText(AccountStore.Account account) {
        String reason = account.getExpiredReason();
        if (AccountStore.REASON_FROZEN.equals(reason)) {
            return R.string.account_frozen;
        }
        if (AccountStore.REASON_CLOSED.equals(reason)) {
            return R.string.account_closed;
        }
        return R.string.account_switch_expired;
    }

    /** 没有昵称，用手机号后两位作为头像文字；后端返回的手机号已脱敏。 */
    private static String label(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "鱼";
        }
        return phone.length() >= 2 ? phone.substring(phone.length() - 2) : phone;
    }

    private static final class AccountHolder extends RecyclerView.ViewHolder {
        private final TextView avatar;
        private final TextView nickname;
        private final TextView phone;
        private final TextView status;
        private final ImageView check;

        private AccountHolder(@NonNull View itemView) {
            super(itemView);
            this.avatar = itemView.findViewById(R.id.tv_account_avatar);
            this.nickname = itemView.findViewById(R.id.tv_account_nickname);
            this.phone = itemView.findViewById(R.id.tv_account_phone);
            this.status = itemView.findViewById(R.id.tv_account_status);
            this.check = itemView.findViewById(R.id.iv_account_check);
        }
    }

    private static final class AddHolder extends RecyclerView.ViewHolder {
        private AddHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
