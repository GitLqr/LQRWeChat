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
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.ISetAliasAtView;
import com.lqr.wechat.util.PinyinUtils;
import com.lqr.wechat.util.UIUtils;

public class SetAliasAtPresenter extends BasePresenter<ISetAliasAtView> {

    private final String mFriendId;

    public SetAliasAtPresenter(BaseActivity context, String friendId) {
        super(context);
        mFriendId = friendId;
    }

    public void setAlias() {
        String displayName = getView().getAlias();
        if (TextUtils.isEmpty(displayName)) {
            UIUtils.showToast(UIUtils.getString(R.string.alias_no_empty));
            return;
        }
        // A stale friend id would leave the local update with no target
        Friend friend = DBManager.getInstance().getFriendById(mFriendId);
        if (friend == null) {
            UIUtils.showToast(UIUtils.getString(R.string.change_fail));
            mContext.finish();
            return;
        }

        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        addSubscription(ApiRetrofit.getInstance().setFriendDisplayName(mFriendId, displayName)
                .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                .subscribe(new BaseSubscriber<BaseResponse<Void>>(response -> {
                    UIUtils.showToast(UIUtils.getString(R.string.change_success));
                    friend.setDisplayName(displayName);
                    friend.setDisplayNameSpelling(PinyinUtils.getPinyin(displayName));
                    DBManager.getInstance().saveOrUpdateFriend(friend);
                    BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_FRIEND);
                    BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.CHANGE_INFO_FOR_USER_INFO);
                    mContext.finish();
                }, mContext::hideWaitingDialog) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.change_fail);
                    }
                }));
    }
}
