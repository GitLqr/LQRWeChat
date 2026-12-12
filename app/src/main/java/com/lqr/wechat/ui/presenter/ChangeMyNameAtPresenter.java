package com.lqr.wechat.ui.presenter;

import android.text.TextUtils;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.manager.BroadcastManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IChangeMyNameAtView;
import com.lqr.wechat.util.UIUtils;

public class ChangeMyNameAtPresenter extends BasePresenter<IChangeMyNameAtView> {

    public ChangeMyNameAtPresenter(BaseActivity context) {
        super(context);
    }

    public void changeMyName() {
        String nickName = getView().getName();
        if (TextUtils.isEmpty(nickName)) {
            return;
        }
        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        addSubscription(ApiRetrofit.getInstance().setName(nickName)
                .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                .subscribe(new BaseSubscriber<BaseResponse<Void>>(response -> {
                    Friend friend = DBManager.getInstance().getFriendById(UserCache.getId());
                    if (friend != null) {
                        friend.setName(nickName);
                        friend.setDisplayName(nickName);
                        DBManager.getInstance().saveOrUpdateFriend(friend);
                        BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.CHANGE_INFO_FOR_ME);
                        BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.CHANGE_INFO_FOR_CHANGE_NAME);
                    }
                    mContext.finish();
                }, mContext::hideWaitingDialog) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.change_fail);
                    }
                }));
    }
}
