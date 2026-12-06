package com.lqr.wechat.ui.presenter;

import android.text.TextUtils;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.exception.ServerException;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.model.response.CheckPhoneResponse;
import com.lqr.wechat.model.response.LoginResponse;
import com.lqr.wechat.model.response.RegisterResponse;
import com.lqr.wechat.model.response.VerifyCodeResponse;
import com.lqr.wechat.ui.activity.LoginActivity;
import com.lqr.wechat.ui.activity.MainActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IRegisterAtView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.RegularUtils;
import com.lqr.wechat.util.UIUtils;

import java.util.concurrent.TimeUnit;

import rx.Observable;
import rx.Subscription;
import rx.android.schedulers.AndroidSchedulers;
import rx.functions.Func1;

public class RegisterAtPresenter extends BasePresenter<IRegisterAtView> {

    private static final int CODE_COUNTDOWN_SECONDS = 60;
    private Subscription mCountdownSubscription;

    public RegisterAtPresenter(BaseActivity context) {
        super(context);
    }

    public void sendCode() {
        String phone = getView().getEtPhone().getText().toString().trim();
        if (TextUtils.isEmpty(phone)) {
            UIUtils.showToast(UIUtils.getString(R.string.phone_not_empty));
            return;
        }

        if (!RegularUtils.isMobile(phone)) {
            UIUtils.showToast(UIUtils.getString(R.string.phone_format_error));
            return;
        }

        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        addSubscription(ApiRetrofit.getInstance().checkPhoneAvailable(AppConst.REGION, phone)
                .compose(RxSchedulers.<CheckPhoneResponse>checkCode())
                .flatMap(new Func1<CheckPhoneResponse, Observable<BaseResponse<Void>>>() {
                    @Override
                    public Observable<BaseResponse<Void>> call(CheckPhoneResponse checkPhoneResponse) {
                        if (checkPhoneResponse.isResult()) {
                            return ApiRetrofit.getInstance().sendCode(AppConst.REGION, phone)
                                    .compose(RxSchedulers.<BaseResponse<Void>>checkCode());
                        }
                        return Observable.error(new ServerException(UIUtils.getString(R.string.phone_not_available)));
                    }
                })
                .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                .subscribe(new BaseSubscriber<BaseResponse<Void>>(response -> changeSendCodeBtn(), mContext::hideWaitingDialog)));
    }

    private void changeSendCodeBtn() {
        if (mCountdownSubscription != null) {
            mCountdownSubscription.unsubscribe();
        }
        updateSendCodeButton(CODE_COUNTDOWN_SECONDS);
        mCountdownSubscription = Observable.interval(1, TimeUnit.SECONDS)
                .take(CODE_COUNTDOWN_SECONDS)
                .map(elapsed -> CODE_COUNTDOWN_SECONDS - elapsed.intValue() - 1)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::updateSendCodeButton, throwable -> {
                    LogUtils.sf(throwable.getLocalizedMessage());
                    updateSendCodeButton(0);
                });
        addSubscription(mCountdownSubscription);
    }

    private void updateSendCodeButton(int remainingSeconds) {
        if (!isViewAttached() || getView().getBtnSendCode() == null) {
            return;
        }
        getView().getBtnSendCode().setEnabled(remainingSeconds == 0);
        getView().getBtnSendCode().setText(remainingSeconds > 0
                ? String.valueOf(remainingSeconds)
                : UIUtils.getString(R.string.send_code_btn_normal_tip));
    }

    public void register() {
        String phone = getView().getEtPhone().getText().toString().trim();
        String password = getView().getEtPwd().getText().toString();
        String nickName = getView().getEtNickName().getText().toString().trim();
        String code = getView().getEtVerifyCode().getText().toString().trim();

        if (TextUtils.isEmpty(phone)) {
            UIUtils.showToast(UIUtils.getString(R.string.phone_not_empty));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            UIUtils.showToast(UIUtils.getString(R.string.password_not_empty));
            return;
        }
        if (TextUtils.isEmpty(nickName)) {
            UIUtils.showToast(UIUtils.getString(R.string.nickname_not_empty));
            return;
        }
        if (TextUtils.isEmpty(code)) {
            UIUtils.showToast(UIUtils.getString(R.string.vertify_code_not_empty));
            return;
        }

        addSubscription(ApiRetrofit.getInstance().verifyCode(AppConst.REGION, phone, code)
                .compose(RxSchedulers.<VerifyCodeResponse>checkCode())
                .flatMap(new Func1<VerifyCodeResponse, Observable<RegisterResponse>>() {
                    @Override
                    public Observable<RegisterResponse> call(VerifyCodeResponse verifyCodeResponse) {
                        return ApiRetrofit.getInstance().register(nickName, password,
                                verifyCodeResponse.getResult().getVerification_token())
                                .compose(RxSchedulers.<RegisterResponse>checkCode());
                    }
                })
                .flatMap(new Func1<RegisterResponse, Observable<LoginResponse>>() {
                    @Override
                    public Observable<LoginResponse> call(RegisterResponse registerResponse) {
                        return ApiRetrofit.getInstance().login(AppConst.REGION, phone, password);
                    }
                })
                .compose(RxSchedulers.<LoginResponse>io_main())
                .subscribe(new BaseSubscriber<LoginResponse>(loginResponse -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    if (loginResponse.getCode() == BaseResponse.SUCCESS_CODE) {
                        UserCache.save(loginResponse.getResult().getId(), phone, loginResponse.getResult().getToken());
                        mContext.jumpToActivityAndClearTask(MainActivity.class);
                    } else {
                        UIUtils.showToast(UIUtils.getString(R.string.login_error));
                        mContext.jumpToActivity(LoginActivity.class);
                        mContext.finish();
                    }
                }) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.login_error);
                    }
                }));
    }
}
