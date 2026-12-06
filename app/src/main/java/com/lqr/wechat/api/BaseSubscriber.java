package com.lqr.wechat.api;

import com.lqr.wechat.R;
import com.lqr.wechat.model.exception.ServerException;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;

import java.io.IOException;

import retrofit2.adapter.rxjava.HttpException;
import rx.Subscriber;
import rx.functions.Action1;

/**
 * Subscriber that closes the waiting dialog and shows a readable error message.
 */
public class BaseSubscriber<T> extends Subscriber<T> {

    private final Action1<? super T> mOnNext;
    private final Runnable mHideLoading;

    public BaseSubscriber(Action1<? super T> onNext) {
        this(onNext, null);
    }

    public BaseSubscriber(Action1<? super T> onNext, Runnable hideLoading) {
        mOnNext = onNext;
        mHideLoading = hideLoading;
    }

    @Override
    public void onNext(T value) {
        if (mOnNext != null) {
            mOnNext.call(value);
        }
    }

    @Override
    public void onCompleted() {
        hideLoading();
    }

    @Override
    public void onError(Throwable e) {
        hideLoading();
        LogUtils.e("network request failed", e);
        UIUtils.showToast(resolveMessage(e));
    }

    /**
     * Override when a request needs its own wording for a failure.
     */
    protected String resolveMessage(Throwable e) {
        if (e instanceof ServerException) {
            ServerException serverError = (ServerException) e;
            if (serverError.getCode() == ServerException.NO_CODE) {
                return serverError.getMessage();
            }
            return messageForCode(serverError.getCode());
        }
        if (e instanceof HttpException) {
            return messageForCode(((HttpException) e).code());
        }
        if (e instanceof IOException) {
            return UIUtils.getString(R.string.please_check_net);
        }
        return UIUtils.getString(R.string.load_error);
    }

    private String messageForCode(int code) {
        switch (code) {
            case 400:
                return UIUtils.getString(R.string.server_error_bad_request);
            case 401:
                return UIUtils.getString(R.string.server_error_auth);
            case 403:
                return UIUtils.getString(R.string.server_error_forbidden);
            case 404:
                return UIUtils.getString(R.string.server_error_not_found);
            default:
                if (code >= 500 && code < 600) {
                    return UIUtils.getString(R.string.server_error_internal);
                }
                return UIUtils.getString(R.string.server_error_default);
        }
    }

    private void hideLoading() {
        if (mHideLoading != null) {
            mHideLoading.run();
        }
    }
}
