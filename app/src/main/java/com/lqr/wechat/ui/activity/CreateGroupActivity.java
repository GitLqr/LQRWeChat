package com.lqr.wechat.ui.activity;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.lqr.recyclerview.LQRRecyclerView;
import com.lqr.wechat.R;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.ui.adapter.QuickIndexBarHelper;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.presenter.CreateGroupAtPresenter;
import com.lqr.wechat.ui.view.ICreateGroupAtView;
import com.lqr.wechat.util.UIUtils;
import com.lqr.wechat.widget.QuickIndexBar;

import java.util.ArrayList;

import butterknife.Bind;

/**
 * @创建者 GitLqr
 * @描述 发起群聊
 */
public class CreateGroupActivity extends BaseActivity<ICreateGroupAtView, CreateGroupAtPresenter> implements ICreateGroupAtView {

    public ArrayList<String> mSelectedTeamMemberAccounts;

    @Bind(R.id.btnToolbarSend)
    Button mBtnToolbarSend;

    @Bind(R.id.rvSelectedContacts)
    LQRRecyclerView mRvSelectedContacts;
    @Bind(R.id.etKey)
    EditText mEtKey;

    private View mHeaderView;
    @Bind(R.id.rvContacts)
    LQRRecyclerView mRvContacts;
    @Bind(R.id.qib)
    QuickIndexBar mQib;
    @Bind(R.id.tvLetter)
    TextView mTvLetter;

    @Override
    public void init() {
        mSelectedTeamMemberAccounts = getIntent().getStringArrayListExtra(IntentKeys.SELECTED_MEMBER);
    }

    @Override
    public void initView() {
        mBtnToolbarSend.setVisibility(View.VISIBLE);
        mBtnToolbarSend.setText(UIUtils.getString(R.string.sure));
        mBtnToolbarSend.setEnabled(false);
        mHeaderView = View.inflate(this, R.layout.header_group_cheat, null);
    }

    @Override
    public void initData() {
        mPresenter.loadContacts();
    }

    @Override
    public void initListener() {
        mBtnToolbarSend.setOnClickListener(v -> {
            if (mSelectedTeamMemberAccounts == null) {
                mPresenter.createGroup();
            } else {
                //添加群成员
                mPresenter.addGroupMembers();
            }
        });
        mHeaderView.findViewById(R.id.tvSelectOneGroup).setOnClickListener(v -> UIUtils.showToast(UIUtils.getString(R.string.select_one_group)));
        QuickIndexBarHelper.bind(mQib, mRvContacts, mTvLetter);
    }

    @Override
    protected CreateGroupAtPresenter createPresenter() {
        return new CreateGroupAtPresenter(this);
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_create_group;
    }

    @Override
    public Button getBtnToolbarSend() {
        return mBtnToolbarSend;
    }

    @Override
    public LQRRecyclerView getRvContacts() {
        return mRvContacts;
    }

    @Override
    public LQRRecyclerView getRvSelectedContacts() {
        return mRvSelectedContacts;
    }

    @Override
    public EditText getEtKey() {
        return mEtKey;
    }

    @Override
    public View getHeaderView() {
        return mHeaderView;
    }
}
