package com.lqr.wechat.ui.presenter;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.lqr.adapter.LQRAdapterForRecyclerView;
import com.lqr.adapter.LQRHeaderAndFooterAdapter;
import com.lqr.adapter.LQRViewHolderForRecyclerView;
import com.lqr.wechat.R;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.ui.activity.UserInfoActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IContactsFgView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.SortUtils;
import com.lqr.wechat.util.UIUtils;

import java.util.ArrayList;
import java.util.List;

import rx.Observable;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;


public class ContactsFgPresenter extends BasePresenter<IContactsFgView> {

    private List<Friend> mData = new ArrayList<>();
    private LQRHeaderAndFooterAdapter mAdapter;

    public ContactsFgPresenter(BaseActivity context) {
        super(context);
    }

    public void loadContacts() {
        setAdapter();
        loadData();
    }

    private void loadData() {
        addSubscription(Observable.fromCallable(() -> DBManager.getInstance().getFriends())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(friends -> {
                    if (!isViewAttached()) {
                        return;
                    }
                    mData.clear();
                    if (friends != null) {
                        mData.addAll(friends);
                    }
                    SortUtils.sortContacts(mData);
                    getView().getFooterView().setText(UIUtils.getString(R.string.count_of_contacts, mData.size()));
                    if (mAdapter != null) {
                        mAdapter.notifyDataSetChanged();
                    }
                }, this::loadError));
    }

    private void setAdapter() {
        if (mAdapter == null) {
            LQRAdapterForRecyclerView adapter = new LQRAdapterForRecyclerView<Friend>(mContext, mData, R.layout.item_contact) {
                @Override
                public void convert(LQRViewHolderForRecyclerView helper, Friend item, int position) {
                    helper.setText(R.id.tvName, item.getDisplayName());
                    ImageView ivHeader = helper.getView(R.id.ivHeader);
                    Glide.with(mContext).load(item.getPortraitUri()).centerCrop().into(ivHeader);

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
            adapter.addFooterView(getView().getFooterView());
            mAdapter = adapter.getHeaderAndFooterAdapter();
            getView().getRvContacts().setAdapter(mAdapter);
        }
        ((LQRAdapterForRecyclerView) mAdapter.getInnerAdapter()).setOnItemClickListener((lqrViewHolder, viewGroup, view, i) -> {
            Intent intent = new Intent(mContext, UserInfoActivity.class);
            intent.putExtra("userInfo", DBManager.getInstance().getUserInfo(mData.get(i - 1).getUserId()));//-1是因为有头部
            mContext.jumpToActivity(intent);
        });
    }

    private void loadError(Throwable throwable) {
        LogUtils.e(throwable.getLocalizedMessage());
        UIUtils.showToast(UIUtils.getString(R.string.load_contacts_error));
    }
}
