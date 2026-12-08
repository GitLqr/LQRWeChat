package com.lqr.wechat.ui.adapter;

import android.view.View;

import com.lqr.adapter.LQRViewHolderForRecyclerView;
import com.lqr.wechat.R;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.util.SortUtils;

import java.util.List;

/**
 * Binds the letter index and divider shared by the contact list adapters.
 */
public final class ContactsAdapterHelper {

    private ContactsAdapterHelper() {
    }

    public static void bindSection(LQRViewHolderForRecyclerView helper, List<Friend> data, int position) {
        String currentLetter = SortUtils.getContactLetter(data.get(position).getDisplayNameSpelling());
        boolean showLetter = position == 0 || !currentLetter.equalsIgnoreCase(
                SortUtils.getContactLetter(data.get(position - 1).getDisplayNameSpelling()));
        helper.setViewVisibility(R.id.tvIndex, showLetter ? View.VISIBLE : View.GONE);
        if (showLetter) {
            helper.setText(R.id.tvIndex, currentLetter);
        }

        int nextIndex = position + 1;
        if (nextIndex < data.size()) {
            String nextLetter = SortUtils.getContactLetter(data.get(nextIndex).getDisplayNameSpelling());
            helper.setViewVisibility(R.id.vLine,
                    currentLetter.equalsIgnoreCase(nextLetter) ? View.VISIBLE : View.INVISIBLE);
        } else {
            helper.setViewVisibility(R.id.vLine, View.GONE);
        }
    }
}
