package com.lqr.wechat.ui.presenter;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.model.response.FriendInvitationResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IPostScriptAtView;
import com.lqr.wechat.util.UIUtils;

public class PostScriptAtPresenter extends BasePresenter<IPostScriptAtView> {

    public PostScriptAtPresenter(BaseActivity context) {
        super(context);
    }

    public void addFriend(String userId) {
        String msg = getView().getEtMsg().getText().toString().trim();
        addSubscription(ApiRetrofit.getInstance().sendFriendInvitation(userId, msg)
                .compose(RxSchedulers.<FriendInvitationResponse>checkCode())
                .compose(RxSchedulers.<FriendInvitationResponse>io_main())
                .subscribe(new BaseSubscriber<FriendInvitationResponse>(response -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    UIUtils.showToast(UIUtils.getString(R.string.request_sent_success));
                    mContext.finish();
                }) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.request_sent_fail);
                    }
                }));
    }
}
