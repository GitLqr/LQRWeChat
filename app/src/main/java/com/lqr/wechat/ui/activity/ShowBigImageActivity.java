package com.lqr.wechat.ui.activity;

import android.net.Uri;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import com.bm.library.PhotoView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.GlideDrawable;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.util.IOUtils;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;
import com.lqr.wechat.widget.BottomMenuPopup;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import butterknife.Bind;
import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;

/**
 * @创建者 GitLqr
 * @描述 查看头像
 */
public class ShowBigImageActivity extends BaseActivity {

    private String mUrl;

    @Bind(R.id.ibToolbarMore)
    ImageButton mIbToolbarMore;
    @Bind(R.id.pv)
    PhotoView mPv;
    @Bind(R.id.pb)
    ProgressBar mPb;

    @Override
    public void init() {
        mUrl = getIntent().getStringExtra(IntentKeys.URL);
    }

    @Override
    public void initView() {
        setToolbarTitle(UIUtils.getString(R.string.header_pic));
        mIbToolbarMore.setVisibility(View.VISIBLE);
        if (TextUtils.isEmpty(mUrl)) {
            finish();
            return;
        }
        mPv.enable();// 启用图片缩放功能
        mPb.setVisibility(View.VISIBLE);
        Glide.with(this).load(Uri.parse(mUrl))
                .placeholder(R.mipmap.default_image)
                .fitCenter()
                .listener(new RequestListener<Uri, GlideDrawable>() {
                    @Override
                    public boolean onException(Exception e, Uri model, Target<GlideDrawable> target, boolean isFirstResource) {
                        mPb.setVisibility(View.GONE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(GlideDrawable resource, Uri model, Target<GlideDrawable> target, boolean isFromMemoryCache, boolean isFirstResource) {
                        mPb.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(mPv);
    }

    @Override
    public void initListener() {
        mIbToolbarMore.setOnClickListener(v -> showPopupMenu());
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_show_big_image;
    }

    private void showPopupMenu() {
        new BottomMenuPopup(this)
                .addItem(R.string.save_to_phone, this::savePic)
                .show();
    }

    private void savePic() {
        Observable<Boolean> save;
        if (mUrl.startsWith("file")) {
            File file = new File(Uri.parse(mUrl).getPath());
            save = Observable.fromCallable(() -> writeToDisk(new FileInputStream(file)));
        } else {
            save = ApiRetrofit.getInstance()
                    .mApi
                    .downloadPic(mUrl)
                    .map(responseBody -> writeToDisk(responseBody.byteStream()));
        }
        //Do the IO on the io thread and show the Toast on the main thread
        save.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::onSaveFinished, throwable -> {
                    LogUtils.e(throwable);
                    onSaveFinished(false);
                });
    }

    private void onSaveFinished(boolean success) {
        UIUtils.showToast(UIUtils.getString(success ? R.string.save_success : R.string.save_fail));
    }

    /**
     * Copy the stream into the header save dir; the stream is always closed
     */
    private boolean writeToDisk(InputStream in) {
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(new File(AppConst.HEADER_SAVE_DIR, System.currentTimeMillis() + "_header.jpg"));
            byte[] buffer = new byte[8 * 1024];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return true;
        } catch (IOException e) {
            LogUtils.e(e);
            return false;
        } finally {
            IOUtils.close(in);
            IOUtils.close(out);
        }
    }
}

