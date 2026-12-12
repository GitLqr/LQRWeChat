package com.lqr.wechat.ui.activity;

import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.lqr.wechat.R;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Groups;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.presenter.SetGroupNameAtPresenter;
import com.lqr.wechat.ui.view.ISetGroupNameAtView;
import com.lqr.wechat.util.SimpleTextWatcher;
import com.lqr.wechat.util.UIUtils;

import butterknife.Bind;
import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;

/**
 * @创建者 GitLqr
 * @描述 设置群名称界面
 */
public class SetGroupNameActivity extends BaseActivity<ISetGroupNameAtView, SetGroupNameAtPresenter> implements ISetGroupNameAtView {

    private String mGroupId;

    @Bind(R.id.btnToolbarSend)
    Button mBtnToolbarSend;
    @Bind(R.id.etName)
    EditText mEtName;

    @Override
    public void init() {
        mGroupId = getIntent().getStringExtra(IntentKeys.GROUP_ID);
    }

    @Override
    public void initView() {
        if (TextUtils.isEmpty(mGroupId)) {
            finish();
            return;
        }
        mBtnToolbarSend.setVisibility(View.VISIBLE);
        mBtnToolbarSend.setText(UIUtils.getString(R.string.save));
    }

    @Override
    public void initData() {
        Observable.fromCallable(() -> DBManager.getInstance().getGroupsById(mGroupId))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(groups -> {
                    if (groups != null) {
                        mEtName.setText(groups.getName());
                        mEtName.setSelection(groups.getName().length());
                        mBtnToolbarSend.setEnabled(groups.getName().length() > 0);
                    }
                });
    }

    @Override
    public void initListener() {
        mEtName.addTextChangedListener(new SimpleTextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBtnToolbarSend.setEnabled(mEtName.getText().toString().trim().length() > 0);
            }

        });
        mBtnToolbarSend.setOnClickListener(v -> mPresenter.setGroupName());
    }

    @Override
    public String getGroupName() {
        return mEtName.getText().toString().trim();
    }

    @Override
    protected SetGroupNameAtPresenter createPresenter() {
        return new SetGroupNameAtPresenter(this, mGroupId);
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_group_name_set;
    }
}
