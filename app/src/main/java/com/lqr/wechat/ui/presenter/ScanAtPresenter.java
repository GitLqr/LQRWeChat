package com.lqr.wechat.ui.presenter;

import android.content.Intent;
import android.text.TextUtils;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Groups;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.model.response.GetGroupInfoResponse;
import com.lqr.wechat.ui.activity.PostScriptActivity;
import com.lqr.wechat.ui.activity.SessionActivity;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IScanAtView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;

import rx.Observable;

public class ScanAtPresenter extends BasePresenter<IScanAtView> {

    public ScanAtPresenter(BaseActivity context) {
        super(context);
    }

    public void handleResult(String result) {
        if (isViewAttached()) {
            getView().resetScanner();
        }
        if (TextUtils.isEmpty(result)) {
            return;
        }
        LogUtils.sf("扫描结果:" + result);
        if (result.startsWith(AppConst.QrCodeCommon.ADD)) {
            openAddFriend(result.substring(AppConst.QrCodeCommon.ADD.length()));
        } else if (result.startsWith(AppConst.QrCodeCommon.JOIN)) {
            joinGroup(result.substring(AppConst.QrCodeCommon.JOIN.length()));
        }
    }

    private void openAddFriend(String account) {
        if (DBManager.getInstance().isMyFriend(account)) {
            UIUtils.showToast(UIUtils.getString(R.string.this_account_was_your_friend));
            return;
        }
        Intent intent = new Intent(mContext, PostScriptActivity.class);
        intent.putExtra(IntentKeys.USER_ID, account);
        mContext.startActivity(intent);
        mContext.finish();
    }

    private void joinGroup(String groupId) {
        if (DBManager.getInstance().isInThisGroup(groupId)) {
            UIUtils.showToast(UIUtils.getString(R.string.you_already_in_this_group));
            return;
        }
        addSubscription(ApiRetrofit.getInstance().JoinGroup(groupId)
                .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                .flatMap(joinGroupResponse -> ApiRetrofit.getInstance().getGroupInfo(groupId)
                        .compose(RxSchedulers.<GetGroupInfoResponse>checkCode()))
                // observeOn must stay after flatMap so the inner request runs off the main thread
                .compose(RxSchedulers.<GetGroupInfoResponse>io_main())
                .subscribe(new BaseSubscriber<GetGroupInfoResponse>(getGroupInfoResponse -> {
                    GetGroupInfoResponse.ResultEntity resultEntity = getGroupInfoResponse.getResult();
                    if (resultEntity == null) {
                        UIUtils.showToast(UIUtils.getString(R.string.select_group_info_fail_please_restart_app));
                        return;
                    }
                    DBManager.getInstance().saveOrUpdateGroup(
                            new Groups(resultEntity.getId(), resultEntity.getName(), null, AppConst.ROLE_OWNER));
                    SessionActivity.start(mContext, resultEntity.getId(), SessionActivity.SESSION_TYPE_GROUP);
                    mContext.finish();
                })));
    }
}
