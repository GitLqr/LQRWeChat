package com.lqr.wechat.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Environment;
import android.support.v4.content.ContextCompat;

import com.cjt2325.cameralibrary.JCameraView;
import com.lqr.wechat.R;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.util.IOUtils;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import kr.co.namee.permissiongen.PermissionFail;
import kr.co.namee.permissiongen.PermissionGen;
import kr.co.namee.permissiongen.PermissionSuccess;


/**
 * @创建者 GitLqr
 * @描述 拍照界面
 */
public class TakePhotoActivity extends BaseActivity {


    private JCameraView mJCameraView;

    @Override
    public void init() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            PermissionGen.with(this)
                    .addRequestCode(AppConst.RequestCode.PERMISSION)
                    .permissions(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO)
                    .request();
    }

    @Override
    public void initView() {
        mJCameraView = (JCameraView) findViewById(R.id.cameraview);
        //(0.0.7+)设置视频保存路径（如果不设置默认为Environment.getExternalStorageDirectory().getPath()）
        mJCameraView.setSaveVideoPath(Environment.getExternalStorageDirectory().getPath());
        //(0.0.8+)设置手动/自动对焦，默认为自动对焦
        mJCameraView.setAutoFoucs(false);
        //设置小视频保存路径
        File file = new File(AppConst.VIDEO_SAVE_DIR);
        if (!file.exists())
            file.mkdirs();
        mJCameraView.setSaveVideoPath(AppConst.VIDEO_SAVE_DIR);
    }

    @Override
    public void initListener() {
        mJCameraView.setCameraViewListener(new JCameraView.CameraViewListener() {
            @Override
            public void quit() {
                //返回按钮的点击时间监听
                finish();
            }

            @Override
            public void captureSuccess(Bitmap bitmap) {
                //获取到拍照成功后返回的Bitmap
                String path = saveBitmap(bitmap, AppConst.PHOTO_SAVE_DIR);
                Intent data = new Intent();
                data.putExtra(IntentKeys.TAKE_PHOTO, true);
                data.putExtra(IntentKeys.PATH, path);
                setResult(RESULT_OK, data);
                finish();
            }

            @Override
            public void recordSuccess(String url) {
                //获取成功录像后的视频路径
                Intent data = new Intent();
                data.putExtra(IntentKeys.TAKE_PHOTO, false);
                data.putExtra(IntentKeys.PATH, url);
                setResult(RESULT_OK, data);
                finish();
            }
        });
    }

    @PermissionSuccess(requestCode = AppConst.RequestCode.PERMISSION)
    public void permissionSuccess() {
        UIUtils.postTaskDelay(() -> {
            recreate();
//            Intent intent = getIntent();
//            finish();
//            startActivity(intent);
        }, AppConst.Delay.CAPTURE);
//        UIUtils.postTaskSafely(() -> recreate());
    }

    @PermissionFail(requestCode = AppConst.RequestCode.PERMISSION)
    public void permissionFail() {
        UIUtils.showToast("获取相机权限失败");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mJCameraView != null)
            mJCameraView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mJCameraView != null)
            mJCameraView.onPause();
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_take_photo;
    }

    /**
     * @return the saved file path, or null if saving failed so the caller does not send an empty path
     */
    public String saveBitmap(Bitmap bm, String dir) {
        File f = new File(dir, "GitLqr_" + System.currentTimeMillis() + ".png");
        if (f.exists()) {
            f.delete();
        }
        FileOutputStream out = null;
        boolean saved = false;
        try {
            out = new FileOutputStream(f);
            saved = bm.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
        } catch (IOException e) {
            LogUtils.e(e);
            //compress may have succeeded before flush failed
            saved = false;
        } finally {
            IOUtils.close(out);
        }
        if (!saved) {
            f.delete();
            return null;
        }
        return f.getAbsolutePath();
    }
}
