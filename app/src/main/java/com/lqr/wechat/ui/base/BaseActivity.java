package com.lqr.wechat.ui.base;

import android.app.Dialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.AppBarLayout;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.jaeger.library.StatusBarUtil;
import com.lqr.wechat.R;
import com.lqr.wechat.app.MyApp;
import com.lqr.wechat.util.UIUtils;
import com.lqr.wechat.widget.CustomDialog;
import com.zhy.autolayout.AutoLinearLayout;

import butterknife.Bind;
import butterknife.ButterKnife;
import kr.co.namee.permissiongen.PermissionGen;
import me.drakeet.materialdialog.MaterialDialog;

public abstract class BaseActivity<V, T extends BasePresenter<V>> extends AppCompatActivity {

    protected T mPresenter;
    private CustomDialog mDialogWaiting;
    private MaterialDialog mMaterialDialog;

    //Not every layout includes the toolbar, and ButterKnife 7 has no @Optional, so look these up manually
    protected AppBarLayout mAppBar;
    protected FrameLayout mToolbar;
    protected ImageView mToolbarNavigation;
    protected View mToolbarDivision;
    protected AutoLinearLayout mLlToolbarTitle;
    protected TextView mToolbarTitle;
    protected TextView mToolbarSubTitle;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyApp.addActivity(this);
        init();
        //Subclasses finish() here or in initView() when the intent extras are missing; the rest would run on bad input
        if (isFinishing()) {
            return;
        }

        //判断是否使用MVP模式
        mPresenter = createPresenter();
        if (mPresenter != null) {
            mPresenter.attachView((V) this);//因为之后所有的子类都要实现对应的View接口
        }

        //子类不再需要设置布局ID，也不再需要使用ButterKnife.bind()
        setContentView(provideContentViewId());
        ButterKnife.bind(this);
        mAppBar = (AppBarLayout) findViewById(R.id.appBar);
        mToolbar = (FrameLayout) findViewById(R.id.flToolbar);
        mToolbarNavigation = (ImageView) findViewById(R.id.ivToolbarNavigation);
        mToolbarDivision = findViewById(R.id.vToolbarDivision);
        mLlToolbarTitle = (AutoLinearLayout) findViewById(R.id.llToolbarTitle);
        mToolbarTitle = (TextView) findViewById(R.id.tvToolbarTitle);
        mToolbarSubTitle = (TextView) findViewById(R.id.tvToolbarSubTitle);

        setupAppBarAndToolbar();

        //沉浸式状态栏
        StatusBarUtil.setColor(this, UIUtils.getColor(R.color.colorPrimaryDark), 10);

        initView();
        if (isFinishing()) {
            return;
        }
        initData();
        initListener();
    }

    /**
     * 设置AppBar和Toolbar
     */
    private void setupAppBarAndToolbar() {
        // Apply the toolbar elevation on Android 5.0 and later.
        if (mAppBar != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mAppBar.setElevation(getResources().getDimension(R.dimen.toolbar_elevation));
        }

        if (mToolbarNavigation != null) {
            mToolbarNavigation.setVisibility(isToolbarCanBack() ? View.VISIBLE : View.GONE);
            mToolbarNavigation.setOnClickListener(v -> onBackPressed());
        }
        if (mToolbarDivision != null) {
            mToolbarDivision.setVisibility(isToolbarCanBack() ? View.VISIBLE : View.GONE);
        }
        if (mLlToolbarTitle != null) {
            mLlToolbarTitle.setPadding(isToolbarCanBack() ? 0 : 40, 0, 0, 0);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        //A dialog still showing when the Activity goes away leaks its window
        hideWaitingDialog();
        hideMaterialDialog();
        super.onDestroy();
        MyApp.removeActivity(this);
        if (mPresenter != null) {
            mPresenter.detachView();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        //grantResults is empty when the request is interrupted, and PermissionGen would treat that as all granted, so do not forward it
        if (grantResults.length > 0) {
            PermissionGen.onRequestPermissionsResult(this, requestCode, permissions, grantResults);
        }
    }

    //在setContentView()调用之前调用，可以设置WindowFeature(如：this.requestWindowFeature(Window.FEATURE_NO_TITLE);)
    public void init() {
    }

    public void initView() {
    }

    public void initData() {
    }

    public void initListener() {
    }

    //用于创建Presenter和判断是否使用MVP模式(由子类实现)
    protected abstract T createPresenter();

    //得到当前界面的布局文件id(由子类实现)
    protected abstract int provideContentViewId();

    /**
     * 是否让Toolbar有返回按钮(默认可以，一般一个应用中除了主界面，其他界面都是可以有返回按钮的)
     */
    protected boolean isToolbarCanBack() {
        return true;
    }

    /**
     * 显示等待提示框
     */
    public Dialog showWaitingDialog(String tip) {
        hideWaitingDialog();
        //Async callbacks may arrive after finish(), and showing then would leak the window
        if (isFinishing()) {
            return null;
        }
        View view = View.inflate(this, R.layout.dialog_waiting, null);
        if (!TextUtils.isEmpty(tip))
            ((TextView) view.findViewById(R.id.tvTip)).setText(tip);
        mDialogWaiting = new CustomDialog(this, view, R.style.MyDialog);
        mDialogWaiting.show();
        mDialogWaiting.setCancelable(false);
        return mDialogWaiting;
    }

    /**
     * 隐藏等待提示框
     */
    public void hideWaitingDialog() {
        if (mDialogWaiting != null) {
            mDialogWaiting.dismiss();
            mDialogWaiting = null;
        }
    }

    /**
     * 显示MaterialDialog
     */
    public MaterialDialog showMaterialDialog(String title, String message, String positiveText, String negativeText, View.OnClickListener positiveButtonClickListener, View.OnClickListener negativeButtonClickListener) {
        hideMaterialDialog();
        if (isFinishing()) {
            return null;
        }
        mMaterialDialog = new MaterialDialog(this);
        if (!TextUtils.isEmpty(title)) {
            mMaterialDialog.setTitle(title);
        }
        if (!TextUtils.isEmpty(message)) {
            mMaterialDialog.setMessage(message);
        }
        if (!TextUtils.isEmpty(positiveText)) {
            mMaterialDialog.setPositiveButton(positiveText, positiveButtonClickListener);
        }
        if (!TextUtils.isEmpty(negativeText)) {
            mMaterialDialog.setNegativeButton(negativeText, negativeButtonClickListener);
        }
        mMaterialDialog.show();
        return mMaterialDialog;
    }

    /**
     * 隐藏MaterialDialog
     */
    public void hideMaterialDialog() {
        if (mMaterialDialog != null) {
            mMaterialDialog.dismiss();
            mMaterialDialog = null;
        }
    }

    public void jumpToActivity(Intent intent) {
        startActivity(intent);
    }

    public void jumpToActivity(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        startActivity(intent);
    }

    public void jumpToActivityAndClearTask(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        //CLEAR_TASK only clears the task when combined with NEW_TASK
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void jumpToActivityAndClearTop(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    /*------------------ toolbar的一些视图操作 ------------------*/
    public void setToolbarTitle(String title) {
        if (mToolbarTitle != null) {
            mToolbarTitle.setText(title);
        }
    }

    public void setToolbarSubTitle(String subTitle) {
        if (mToolbarSubTitle != null) {
            mToolbarSubTitle.setText(subTitle);
            mToolbarSubTitle.setVisibility(subTitle.length() > 0 ? View.VISIBLE : View.GONE);
        }
    }

    public void setToolbarTitleVisible(boolean visible) {
        if (mToolbarTitle != null) {
            mToolbarTitle.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

}
