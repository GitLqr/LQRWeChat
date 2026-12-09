package com.lqr.wechat.util;

import android.widget.ImageView;

import cn.bingoogolapple.qrcode.zxing.QRCodeEncoder;
import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;

/**
 * Encodes a QR code off the main thread and shows it in an ImageView.
 */
public final class QrCodeHelper {

    private static final int QR_CODE_SIZE_DP = 100;

    private QrCodeHelper() {
    }

    public static void setQRCode(ImageView imageView, String content) {
        Observable.fromCallable(() -> QRCodeEncoder.syncEncodeQRCode(content, UIUtils.dip2Px(QR_CODE_SIZE_DP)))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(bitmap -> imageView.setImageBitmap(bitmap),
                        throwable -> LogUtils.sf(throwable.getLocalizedMessage()));
    }
}
