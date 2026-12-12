package com.lqr.wechat.ui.activity;

import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.lqr.wechat.R;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.presenter.SetAliasAtPresenter;
import com.lqr.wechat.ui.view.ISetAliasAtView;
import com.lqr.wechat.util.SimpleTextWatcher;
import com.lqr.wechat.util.UIUtils;

import butterknife.Bind;

/**
 * @创建者 GitLqr
 * @描述 设备备注界面
 */

public class SetAliasActivity extends BaseActivity<ISetAliasAtView, SetAliasAtPresenter> implements ISetAliasAtView {

    private String mFriendId;
    private Friend mFriend;

    @Bind(R.id.btnToolbarSend)
    Button mBtnToolbarSend;
    @Bind(R.id.etAlias)
    EditText mEtAlias;

    @Override
    public void init() {
        mFriendId = getIntent().getStringExtra(IntentKeys.USER_ID);
    }

    @Override
    public void initView() {
        if (TextUtils.isEmpty(mFriendId)) {
            finish();
            return;
        }

        mBtnToolbarSend.setVisibility(View.VISIBLE);
        mBtnToolbarSend.setText(UIUtils.getString(R.string.complete));
    }

    @Override
    public void initData() {
        mFriend = DBManager.getInstance().getFriendById(mFriendId);
        if (mFriend != null)
            mEtAlias.setText(mFriend.getDisplayName());
        mEtAlias.setSelection(mEtAlias.getText().toString().trim().length());
    }

    @Override
    public void initListener() {
        mEtAlias.addTextChangedListener(new SimpleTextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBtnToolbarSend.setEnabled(mEtAlias.getText().toString().trim().length() > 0 ? true : false);
            }

        });

        mBtnToolbarSend.setOnClickListener(v -> mPresenter.setAlias());
    }

    @Override
    public String getAlias() {
        return mEtAlias.getText().toString().trim();
    }

    @Override
    protected SetAliasAtPresenter createPresenter() {
        return new SetAliasAtPresenter(this, mFriendId);
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_set_alias;
    }
}
