package com.lqr.wechat.ui.presenter;

import android.net.Uri;
import android.text.TextUtils;

import com.bumptech.glide.Glide;
import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.response.GetUserInfoByIdResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IMeFgView;
import com.lqr.wechat.util.UIUtils;

import io.rong.imlib.model.UserInfo;


public class MeFgPresenter extends BasePresenter<IMeFgView> {

    private UserInfo mUserInfo;
    private boolean isFirst = true;

    public MeFgPresenter(BaseActivity context) {
        super(context);
    }

    public void loadUserInfo() {
        mUserInfo = DBManager.getInstance().getUserInfo(UserCache.getId());
        if (mUserInfo == null || isFirst) {
            isFirst = false;
            addSubscription(ApiRetrofit.getInstance().getUserInfoById(UserCache.getId())
                    .compose(RxSchedulers.<GetUserInfoByIdResponse>checkCode())
                    .compose(RxSchedulers.<GetUserInfoByIdResponse>io_main())
                    .subscribe(new BaseSubscriber<GetUserInfoByIdResponse>(getUserInfoByIdResponse -> {
                        if (!isViewAttached()) {
                            return;
                        }
                        GetUserInfoByIdResponse.ResultEntity result = getUserInfoByIdResponse.getResult();
                        if (result == null) {
                            return;
                        }

                        String portraitUri = result.getPortraitUri();
                        mUserInfo = new UserInfo(UserCache.getId(), result.getNickname(), Uri.parse(portraitUri == null ? "" : portraitUri));
                        if (TextUtils.isEmpty(mUserInfo.getPortraitUri().toString())) {
                            String defaultPortraitUri = DBManager.getInstance().getPortraitUri(mUserInfo);
                            mUserInfo.setPortraitUri(Uri.parse(defaultPortraitUri == null ? "" : defaultPortraitUri));
                        }

                        DBManager.getInstance().saveOrUpdateFriend(new Friend(mUserInfo.getUserId(), mUserInfo.getName(), mUserInfo.getPortraitUri().toString()));
                        fillView();
                    })));
        } else {
            fillView();
        }
    }

    public void refreshUserInfo() {
        UserInfo userInfo = DBManager.getInstance().getUserInfo(UserCache.getId());
        if (userInfo == null) {
            loadUserInfo();
        } else {
            mUserInfo = userInfo;
            fillView();
        }
    }

    public void fillView() {
        if (mUserInfo != null && isViewAttached()) {
            Glide.with(mContext).load(mUserInfo.getPortraitUri())
                    .placeholder(R.drawable.default_header).error(R.drawable.default_header).centerCrop().into(getView().getIvHeader());
            getView().getTvAccount().setText(UIUtils.getString(R.string.my_chat_account, mUserInfo.getUserId()));
            getView().getTvName().setText(mUserInfo.getName());
        }
    }

    public UserInfo getUserInfo() {
        return mUserInfo;
    }
}
