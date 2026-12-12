package com.lqr.wechat.ui.presenter;

import android.app.Activity;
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
import com.lqr.wechat.manager.BroadcastManager;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.ISetGroupNameAtView;
import com.lqr.wechat.util.UIUtils;

public class SetGroupNameAtPresenter extends BasePresenter<ISetGroupNameAtView> {

    private final String mGroupId;

    public SetGroupNameAtPresenter(BaseActivity context, String groupId) {
        super(context);
        mGroupId = groupId;
    }

    public void setGroupName() {
        String groupName = getView().getGroupName();
        if (TextUtils.isEmpty(groupName)) {
            return;
        }
        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        addSubscription(ApiRetrofit.getInstance().setGroupName(mGroupId, groupName)
                .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                .subscribe(new BaseSubscriber<BaseResponse<Void>>(response -> {
                    Groups groups = DBManager.getInstance().getGroupsById(mGroupId);
                    if (groups != null) {
                        groups.setName(groupName);
                        groups.saveOrUpdate("groupid=?", groups.getGroupId());
                    }
                    BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_CONVERSATIONS);
                    BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_CURRENT_SESSION_NAME);
                    UIUtils.showToast(UIUtils.getString(R.string.set_success));
                    Intent data = new Intent();
                    data.putExtra(IntentKeys.GROUP_NAME, groupName);
                    mContext.setResult(Activity.RESULT_OK, data);
                    mContext.finish();
                }, mContext::hideWaitingDialog) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.set_fail);
                    }
                }));
    }
}
