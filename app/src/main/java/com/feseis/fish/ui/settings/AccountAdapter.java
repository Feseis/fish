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
import com.feseis.fish.account.AccountFormat;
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
    private boolean showAdd = true;

    public AccountAdapter(Listener listener) {
        this.listener = listener;
    }

    /** 登录页只展示已保存账号，隐藏末尾「添加账号」行。 */
    public void setShowAdd(boolean showAdd) {
        this.showAdd = showAdd;
        this.notifyDataSetChanged();
    }

    public void submit(List<AccountStore.Account> data, String activeId) {
        this.accounts.clear();
        this.accounts.addAll(data);
        this.activeId = activeId == null ? "" : activeId;
        this.notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return this.showAdd && position == this.accounts.size()
                ? TYPE_ADD : TYPE_ACCOUNT;
    }

    @Override
    public int getItemCount() {
        return this.accounts.size() + (this.showAdd ? 1 : 0);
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
        bindAccountRow(holder.itemView, this.accounts.get(position), this.activeId, this.listener);
    }

    /** 绑定一行账号；登录页与账号中心共用，避免两套展示逻辑。 */
    public static void bindAccountRow(View row, AccountStore.Account account, String activeId,
                                      Listener listener) {
        TextView avatar = row.findViewById(R.id.tv_account_avatar);
        TextView nickname = row.findViewById(R.id.tv_account_nickname);
        TextView phone = row.findViewById(R.id.tv_account_phone);
        TextView status = row.findViewById(R.id.tv_account_status);
        ImageView check = row.findViewById(R.id.iv_account_check);

        avatar.setText(AccountFormat.avatarLabel(account.getPhone()));
        int color = AVATAR_COLORS[(account.getAccountId().hashCode() & 0x7fffffff)
                % AVATAR_COLORS.length];
        avatar.setBackgroundTintList(ColorStateList.valueOf(color));
        nickname.setText(nicknameWithOccupation(nickname.getContext(), account));
        phone.setText(account.getPhone() == null ? "" : account.getPhone());
        status.setText(statusText(account));
        status.setVisibility(account.isExpired() ? View.VISIBLE : View.GONE);
        check.setVisibility(account.getAccountId().equals(activeId) ? View.VISIBLE : View.GONE);
        row.setAlpha(account.isExpired() ? 0.55f : 1f);
        row.setOnClickListener(v -> listener.onAccountClick(account));
    }

    /** 昵称后追加淡灰色小号职业标签；昵称缺失时用「飞鱼用户 + 手机尾号」。 */
    private static CharSequence nicknameWithOccupation(Context context,
                                                       AccountStore.Account account) {
        String name = AccountFormat.displayName(context, account);
        String occupation = AccountFormat.occupationLabel(context, account);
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

    private static final class AccountHolder extends RecyclerView.ViewHolder {
        private AccountHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    private static final class AddHolder extends RecyclerView.ViewHolder {
        private AddHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
