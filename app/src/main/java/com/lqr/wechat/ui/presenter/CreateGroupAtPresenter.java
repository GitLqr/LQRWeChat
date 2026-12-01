package com.lqr.wechat.ui.presenter;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.lqr.adapter.LQRAdapterForRecyclerView;
import com.lqr.adapter.LQRHeaderAndFooterAdapter;
import com.lqr.adapter.LQRViewHolderForRecyclerView;
import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.db.model.Groups;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.response.CreateGroupResponse;
import com.lqr.wechat.ui.activity.CreateGroupActivity;
import com.lqr.wechat.ui.activity.SessionActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.ICreateGroupAtView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.SortUtils;
import com.lqr.wechat.util.UIUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;


public class CreateGroupAtPresenter extends BasePresenter<ICreateGroupAtView> {

    private List<Friend> mData = new ArrayList<>();
    private List<Friend> mSelectedData = new ArrayList<>();
    private LQRHeaderAndFooterAdapter mAdapter;
    private LQRAdapterForRecyclerView<Friend> mSelectedAdapter;

    public CreateGroupAtPresenter(BaseActivity context) {
        super(context);
    }

    public void loadContacts() {
        loadData();
        setAdapter();
        setSelectedAdapter();
    }

    private void loadData() {
        addSubscription(Observable.just(DBManager.getInstance().getFriends())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(friends -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    if (friends != null && friends.size() > 0) {
                        mData.clear();
                        mData.addAll(friends);
                        //整理排序
                        SortUtils.sortContacts(mData);
                        if (mAdapter != null)
                            mAdapter.notifyDataSetChanged();
                    }
                }, this::loadError));
    }

    private void setAdapter() {
        if (mAdapter == null) {
            LQRAdapterForRecyclerView adapter = new LQRAdapterForRecyclerView<Friend>(mContext, mData, R.layout.item_contact) {
                @Override
                public void convert(LQRViewHolderForRecyclerView helper, Friend item, int position) {
                    helper.setText(R.id.tvName, item.getDisplayName()).setViewVisibility(R.id.cb, View.VISIBLE);
                    ImageView ivHeader = helper.getView(R.id.ivHeader);
                    Glide.with(mContext).load(item.getPortraitUri()).centerCrop().into(ivHeader);
                    CheckBox cb = helper.getView(R.id.cb);

                    //如果添加群成员的话，需要判断是否已经在群中
                    if (((CreateGroupActivity) mContext).mSelectedTeamMemberAccounts != null &&
                            ((CreateGroupActivity) mContext).mSelectedTeamMemberAccounts.contains(item.getUserId())) {
                        cb.setChecked(true);
                        helper.setEnabled(R.id.cb, false).setEnabled(R.id.root, false);
                    } else {
                        helper.setEnabled(R.id.cb, true).setEnabled(R.id.root, true);
                        //没有在已有群中的联系人，根据当前的选中结果判断
                        cb.setChecked(mSelectedData.contains(item) ? true : false);
                    }

                    String currentLetter = SortUtils.getContactLetter(item.getDisplayNameSpelling());
                    boolean showLetter = position == 0 || !currentLetter.equalsIgnoreCase(
                            SortUtils.getContactLetter(mData.get(position - 1).getDisplayNameSpelling()));
                    helper.setViewVisibility(R.id.tvIndex, showLetter ? View.VISIBLE : View.GONE);
                    if (showLetter) {
                        helper.setText(R.id.tvIndex, currentLetter);
                    }

                    int nextIndex = position + 1;
                    if (nextIndex < mData.size()) {
                        String nextLetter = SortUtils.getContactLetter(mData.get(nextIndex).getDisplayNameSpelling());
                        helper.setViewVisibility(R.id.vLine,
                                currentLetter.equalsIgnoreCase(nextLetter) ? View.VISIBLE : View.INVISIBLE);
                    } else {
                        helper.setViewVisibility(R.id.vLine, View.GONE);
                    }
                }
            };
            adapter.addHeaderView(getView().getHeaderView());
            mAdapter = adapter.getHeaderAndFooterAdapter();
            getView().getRvContacts().setAdapter(mAdapter);

            ((LQRAdapterForRecyclerView) mAdapter.getInnerAdapter()).setOnItemClickListener((lqrViewHolder, viewGroup, view, i) -> {
                //选中或反选
                Friend friend = mData.get(i - 1);
                if (mSelectedData.contains(friend)) {
                    mSelectedData.remove(friend);
                } else {
                    mSelectedData.add(friend);
                }
                mSelectedAdapter.notifyDataSetChangedWrapper();
                mAdapter.notifyDataSetChanged();
                if (mSelectedData.size() > 0) {
                    getView().getBtnToolbarSend().setEnabled(true);
                    getView().getBtnToolbarSend().setText(UIUtils.getString(R.string.sure_with_count, mSelectedData.size()));
                } else {
                    getView().getBtnToolbarSend().setEnabled(false);
                    getView().getBtnToolbarSend().setText(UIUtils.getString(R.string.sure));
                }
            });
        }
    }

    private void setSelectedAdapter() {
        if (mSelectedAdapter == null) {
            mSelectedAdapter = new LQRAdapterForRecyclerView<Friend>(mContext, mSelectedData, R.layout.item_selected_contact) {
                @Override
                public void convert(LQRViewHolderForRecyclerView helper, Friend item, int position) {
                    ImageView ivHeader = helper.getView(R.id.ivHeader);
                    Glide.with(mContext).load(item.getPortraitUri()).centerCrop().into(ivHeader);
                }
            };
            getView().getRvSelectedContacts().setAdapter(mSelectedAdapter);
        }
    }

    public void addGroupMembers() {
        ArrayList<String> selectedIds = new ArrayList<>(mSelectedData.size());
        for (int i = 0; i < mSelectedData.size(); i++) {
            Friend friend = mSelectedData.get(i);
            selectedIds.add(friend.getUserId());
        }
        Intent data = new Intent();
        data.putStringArrayListExtra("selectedIds", selectedIds);
        mContext.setResult(Activity.RESULT_OK, data);
        mContext.finish();
    }

    public void createGroup() {
        if (mSelectedData.isEmpty()) {
            return;
        }
        String currentUserId = UserCache.getId();
        Friend currentUser = DBManager.getInstance().getFriendById(currentUserId);
        if (TextUtils.isEmpty(currentUserId) || currentUser == null) {
            UIUtils.showToast(UIUtils.getString(R.string.create_group_fail));
            return;
        }

        Set<String> memberIds = new LinkedHashSet<>();
        memberIds.add(currentUserId);
        List<String> groupNames = new ArrayList<>(3);
        groupNames.add(TextUtils.isEmpty(currentUser.getName()) ? currentUserId : currentUser.getName());
        for (Friend friend : mSelectedData) {
            if (friend != null && !TextUtils.isEmpty(friend.getUserId()) && memberIds.add(friend.getUserId())) {
                if (groupNames.size() < 3) {
                    groupNames.add(TextUtils.isEmpty(friend.getName()) ? friend.getUserId() : friend.getName());
                }
            }
        }
        if (memberIds.size() == 1) {
            return;
        }
        List<String> selectedIds = new ArrayList<>(memberIds);
        String groupName = TextUtils.join("、", groupNames);

        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        ApiRetrofit.getInstance().createGroup(groupName, selectedIds)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(createGroupResponse -> {
                    if (isViewAttached()) {
                        mContext.hideWaitingDialog();
                    }
                    if (createGroupResponse != null && createGroupResponse.getCode() == 200
                            && createGroupResponse.getResult() != null && !TextUtils.isEmpty(createGroupResponse.getResult().getId())) {
                        CreateGroupResponse.ResultEntity resultEntity = createGroupResponse.getResult();
                        DBManager.getInstance().saveOrUpdateGroup(new Groups(resultEntity.getId(), groupName, null, String.valueOf(0)));
                        if (!isViewAttached()) {
                            return;
                        }
                        UIUtils.showToast(UIUtils.getString(R.string.create_group_success));
                        Intent intent = new Intent(mContext, SessionActivity.class);
                        intent.putExtra("sessionId", resultEntity.getId());
                        intent.putExtra("sessionType", SessionActivity.SESSION_TYPE_GROUP);
                        mContext.jumpToActivity(intent);
                        mContext.finish();
                    } else if (isViewAttached()) {
                        UIUtils.showToast(UIUtils.getString(R.string.create_group_fail));
                    }
                }, this::createGroupError);
    }

    private void createGroupError(Throwable throwable) {
        loadError(throwable);
        if (isViewAttached()) {
            UIUtils.showToast(UIUtils.getString(R.string.create_group_fail));
        }
    }

    private void loadError(Throwable throwable) {
        if (!isViewAttached()) {
            return;
        }
        LogUtils.sf(throwable.getLocalizedMessage());
        mContext.hideWaitingDialog();
    }
}
