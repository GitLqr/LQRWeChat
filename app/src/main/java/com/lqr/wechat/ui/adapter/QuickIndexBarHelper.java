package com.lqr.wechat.ui.adapter;

import android.view.View;
import android.widget.TextView;

import com.lqr.adapter.LQRAdapterForRecyclerView;
import com.lqr.adapter.LQRHeaderAndFooterAdapter;
import com.lqr.recyclerview.LQRRecyclerView;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.util.SortUtils;
import com.lqr.wechat.widget.QuickIndexBar;

import java.util.List;

/**
 * Connects a QuickIndexBar to the contact list it scrolls.
 */
public final class QuickIndexBarHelper {

    private QuickIndexBarHelper() {
    }

    public static void bind(QuickIndexBar bar, LQRRecyclerView recyclerView, TextView letterView) {
        bar.setOnLetterUpdateListener(new QuickIndexBar.OnLetterUpdateListener() {
            @Override
            public void onLetterUpdate(String letter) {
                letterView.setVisibility(View.VISIBLE);
                letterView.setText(letter);
                moveToLetter(recyclerView, letter);
            }

            @Override
            public void onLetterCancel() {
                letterView.setVisibility(View.GONE);
            }
        });
    }

    private static void moveToLetter(LQRRecyclerView recyclerView, String letter) {
        // Both "↑" and "☆" jump to the top
        if ("↑".equalsIgnoreCase(letter) || "☆".equalsIgnoreCase(letter)) {
            recyclerView.moveToPosition(0);
            return;
        }
        List<Friend> data = ((LQRAdapterForRecyclerView) ((LQRHeaderAndFooterAdapter) recyclerView.getAdapter()).getInnerAdapter()).getData();
        for (int i = 0; i < data.size(); i++) {
            if (SortUtils.getContactLetter(data.get(i).getDisplayNameSpelling()).equalsIgnoreCase(letter)) {
                recyclerView.moveToPosition(i);
                break;
            }
        }
    }
}
