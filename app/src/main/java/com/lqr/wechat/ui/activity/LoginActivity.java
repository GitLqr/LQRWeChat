package com.lqr.wechat.ui.activity;


import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.lqr.wechat.R;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.presenter.LoginAtPresenter;
import com.lqr.wechat.ui.view.ILoginAtView;
import com.lqr.wechat.util.InputFocusHelper;
import com.lqr.wechat.util.SimpleTextWatcher;

import butterknife.Bind;

/**
 * @创建者 GitLqr
 * @描述 登录界面
 */
public class LoginActivity extends BaseActivity<ILoginAtView, LoginAtPresenter> implements ILoginAtView {

    @Bind(R.id.ibAddMenu)
    ImageButton mIbAddMenu;

    @Bind(R.id.etPhone)
    EditText mEtPhone;
    @Bind(R.id.vLinePhone)
    View mVLinePhone;

    @Bind(R.id.etPwd)
    EditText mEtPwd;
    @Bind(R.id.vLinePwd)
    View mVLinePwd;

    @Bind(R.id.tvProblems)
    TextView mTvProblems;
    @Bind(R.id.btnLogin)
    Button mBtnLogin;
    @Bind(R.id.tvOtherLogin)
    TextView mTvOtherLogin;

    TextWatcher watcher = new SimpleTextWatcher() {

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            mBtnLogin.setEnabled(canLogin());
        }

    };

    @Override
    public void initView() {
        mIbAddMenu.setVisibility(View.GONE);
    }

    @Override
    public void initListener() {
        mEtPwd.addTextChangedListener(watcher);
        mEtPhone.addTextChangedListener(watcher);
        InputFocusHelper.bindUnderline(mEtPwd, mVLinePwd);
        InputFocusHelper.bindUnderline(mEtPhone, mVLinePhone);

        mBtnLogin.setOnClickListener(v -> mPresenter.login());
    }

    private boolean canLogin() {
        int pwdLength = mEtPwd.getText().toString().length();
        int phoneLength = mEtPhone.getText().toString().trim().length();
        if (pwdLength > 0 && phoneLength > 0) {
            return true;
        }
        return false;
    }


    @Override
    protected LoginAtPresenter createPresenter() {
        return new LoginAtPresenter(this);
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_login;
    }

    @Override
    public EditText getEtPhone() {
        return mEtPhone;
    }

    @Override
    public EditText getEtPwd() {
        return mEtPwd;
    }
}