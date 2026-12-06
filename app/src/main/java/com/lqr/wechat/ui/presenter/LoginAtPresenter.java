package com.lqr.wechat.ui.presenter;

import android.text.TextUtils;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.response.LoginResponse;
import com.lqr.wechat.ui.activity.MainActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.ILoginAtView;
import com.lqr.wechat.util.UIUtils;

public class LoginAtPresenter extends BasePresenter<ILoginAtView> {

    public LoginAtPresenter(BaseActivity context) {
        super(context);
    }

    public void login() {
        String phone = getView().getEtPhone().getText().toString().trim();
        String pwd = getView().getEtPwd().getText().toString();

        if (TextUtils.isEmpty(phone)) {
            UIUtils.showToast(UIUtils.getString(R.string.phone_not_empty));
            return;
        }
        if (TextUtils.isEmpty(pwd)) {
            UIUtils.showToast(UIUtils.getString(R.string.password_not_empty));
            return;
        }

        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        addSubscription(ApiRetrofit.getInstance().login(AppConst.REGION, phone, pwd)
                .compose(RxSchedulers.<LoginResponse>checkCode())
                .compose(RxSchedulers.<LoginResponse>io_main())
                .subscribe(new BaseSubscriber<LoginResponse>(loginResponse -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    UserCache.save(loginResponse.getResult().getId(), phone, loginResponse.getResult().getToken());
                    mContext.jumpToActivityAndClearTask(MainActivity.class);
                }, mContext::hideWaitingDialog) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.login_error);
                    }
                }));
    }
}
