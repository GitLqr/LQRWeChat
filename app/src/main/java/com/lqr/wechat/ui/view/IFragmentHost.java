package com.lqr.wechat.ui.view;

public interface IFragmentHost {
    void jumpToActivity(Class<?> activity);

    void jumpToActivityAndClearTop(Class<?> activity);

    void setContactsRedDotVisible(boolean visible);

    void setUnreadCount(int count);

    void setMainTitle(String title);
}
