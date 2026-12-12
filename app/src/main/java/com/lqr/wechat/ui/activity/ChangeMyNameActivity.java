package com.lqr.wechat.ui.activity;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.lqr.wechat.R;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.presenter.ChangeMyNameAtPresenter;
import com.lqr.wechat.ui.view.IChangeMyNameAtView;
import com.lqr.wechat.util.SimpleTextWatcher;
import com.lqr.wechat.util.UIUtils;

import butterknife.Bind;
import io.rong.imlib.model.UserInfo;

/**
 * @创建者 GitLqr
 * @描述 更改名字界面
 */
public class ChangeMyNameActivity extends BaseActivity<IChangeMyNameAtView, ChangeMyNameAtPresenter> implements IChangeMyNameAtView {

    @Bind(R.id.btnToolbarSend)
    Button mBtnToolbarSend;
    @Bind(R.id.etName)
    EditText mEtName;

    @Override
    public void initView() {
        mBtnToolbarSend.setText(UIUtils.getString(R.string.save));
        mBtnToolbarSend.setVisibility(View.VISIBLE);
        UserInfo userInfo = DBManager.getInstance().getUserInfo(UserCache.getId());
        if (userInfo != null)
            mEtName.setText(userInfo.getName());
        mEtName.setSelection(mEtName.getText().toString().trim().length());
    }

    @Override
    public void initListener() {
        mBtnToolbarSend.setOnClickListener(v -> mPresenter.changeMyName());
        mEtName.addTextChangedListener(new SimpleTextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (mEtName.getText().toString().trim().length() > 0) {
                    mBtnToolbarSend.setEnabled(true);
                } else {
                    mBtnToolbarSend.setEnabled(false);
                }
            }

        });
    }

    @Override
    public String getName() {
        return mEtName.getText().toString().trim();
    }

    @Override
    protected ChangeMyNameAtPresenter createPresenter() {
        return new ChangeMyNameAtPresenter(this);
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_change_name;
    }
}
