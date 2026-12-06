package com.lqr.wechat.ui.presenter;

import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.View;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.model.response.GetUserInfoByIdResponse;
import com.lqr.wechat.model.response.GetUserInfoByPhoneResponse;
import com.lqr.wechat.ui.activity.UserInfoActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.ISearchUserAtView;
import com.lqr.wechat.util.RegularUtils;
import com.lqr.wechat.util.UIUtils;

import io.rong.imlib.model.UserInfo;
import rx.Observable;

public class SearchUserAtPresenter extends BasePresenter<ISearchUserAtView> {

    public SearchUserAtPresenter(BaseActivity context) {
        super(context);
    }

    public void searchUser() {
        String content = getView().getEtSearchContent().getText().toString().trim();

        if (TextUtils.isEmpty(content)) {
            UIUtils.showToast(UIUtils.getString(R.string.content_no_empty));
            return;
        }

        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        Observable<UserInfo> source;
        if (RegularUtils.isMobile(content)) {
            source = ApiRetrofit.getInstance().getUserInfoFromPhone(AppConst.REGION, content)
                    .compose(RxSchedulers.<GetUserInfoByPhoneResponse>checkCode())
                    .map(response -> toUserInfo(response.getResult().getId(),
                            response.getResult().getNickname(), response.getResult().getPortraitUri()));
        } else {
            source = ApiRetrofit.getInstance().getUserInfoById(content)
                    .compose(RxSchedulers.<GetUserInfoByIdResponse>checkCode())
                    .map(response -> toUserInfo(response.getResult().getId(),
                            response.getResult().getNickname(), response.getResult().getPortraitUri()));
        }
        addSubscription(source.compose(RxSchedulers.<UserInfo>io_main())
                .subscribe(new BaseSubscriber<UserInfo>(userInfo -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    Intent intent = new Intent(mContext, UserInfoActivity.class);
                    intent.putExtra("userInfo", userInfo);
                    mContext.jumpToActivity(intent);
                }, mContext::hideWaitingDialog) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        if (isViewAttached()) {
                            getView().getRlNoResultTip().setVisibility(View.VISIBLE);
                            getView().getLlSearch().setVisibility(View.GONE);
                        }
                        return UIUtils.getString(R.string.load_error);
                    }
                }));
    }

    private UserInfo toUserInfo(String id, String nickname, String portraitUri) {
        return new UserInfo(id, nickname, Uri.parse(portraitUri));
    }
}
