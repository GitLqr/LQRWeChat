package com.lqr.wechat.widget;

import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.lqr.wechat.R;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.util.PopupWindowUtils;
import com.lqr.wechat.util.UIUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Bottom popup menu with one or more text items.
 */
public final class BottomMenuPopup {

    private final BaseActivity mActivity;
    private final List<Item> mItems = new ArrayList<>();
    private LinearLayout mContentView;
    private PopupWindow mPopupWindow;

    public BottomMenuPopup(BaseActivity activity) {
        mActivity = activity;
    }

    public BottomMenuPopup addItem(int textResId, Runnable action) {
        mItems.add(new Item(textResId, action));
        return this;
    }

    public void show() {
        if (mContentView == null) {
            build();
        }
        mPopupWindow = PopupWindowUtils.getPopupWindowAtLocation(mContentView,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                mActivity.getWindow().getDecorView().getRootView(), Gravity.BOTTOM, 0, 0);
        mPopupWindow.setOnDismissListener(() -> PopupWindowUtils.makeWindowLight(mActivity));
        PopupWindowUtils.makeWindowDark(mActivity);
    }

    public void dismiss() {
        if (mPopupWindow != null) {
            mPopupWindow.dismiss();
            mPopupWindow = null;
        }
    }

    private void build() {
        mContentView = new LinearLayout(mActivity);
        mContentView.setOrientation(LinearLayout.VERTICAL);
        mContentView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mContentView.setBackgroundColor(UIUtils.getColor(R.color.white));
        for (Item item : mItems) {
            TextView textView = new TextView(mActivity);
            textView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, UIUtils.dip2Px(45)));
            textView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
            textView.setPadding(UIUtils.dip2Px(20), 0, 0, 0);
            textView.setTextColor(UIUtils.getColor(R.color.gray0));
            textView.setTextSize(14);
            textView.setText(UIUtils.getString(item.textResId));
            textView.setOnClickListener(v -> {
                dismiss();
                item.action.run();
            });
            mContentView.addView(textView);
        }
    }

    private static final class Item {
        final int textResId;
        final Runnable action;

        Item(int textResId, Runnable action) {
            this.textResId = textResId;
            this.action = action;
        }
    }
}
