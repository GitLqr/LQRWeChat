package com.lqr.wechat.ui.view;

import com.lqr.recyclerview.LQRRecyclerView;

public interface IRecentMessageFgView {

    LQRRecyclerView getRvRecentMessage();

    void updateUnreadCount(int count);

}
