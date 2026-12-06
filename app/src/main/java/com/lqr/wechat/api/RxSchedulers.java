package com.lqr.wechat.api;

import com.lqr.wechat.model.exception.ServerException;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.model.response.IResponse;

import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;

/**
 * Shared operators for network requests.
 */
public final class RxSchedulers {

    private RxSchedulers() {
    }

    /**
     * Run the request on IO and deliver every item on the main thread.
     */
    public static <T> Observable.Transformer<T, T> io_main() {
        return observable -> observable
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Keep successful responses and turn business errors into a ServerException.
     */
    public static <T extends IResponse> Observable.Transformer<T, T> checkCode() {
        return observable -> observable.flatMap(response -> {
            if (response == null) {
                return Observable.error(new ServerException("empty response"));
            }
            int code = response.getCode();
            if (code == BaseResponse.SUCCESS_CODE) {
                return Observable.just(response);
            }
            return Observable.error(new ServerException(code));
        });
    }
}
