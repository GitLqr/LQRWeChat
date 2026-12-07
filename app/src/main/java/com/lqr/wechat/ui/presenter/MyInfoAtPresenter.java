package com.lqr.wechat.ui.presenter;

import com.bumptech.glide.Glide;
import com.lqr.imagepicker.bean.ImageItem;
import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.manager.BroadcastManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.model.response.QiNiuTokenResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IMyInfoAtView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;
import com.qiniu.android.storage.UploadManager;

import java.io.File;

import io.rong.imlib.model.UserInfo;

public class MyInfoAtPresenter extends BasePresenter<IMyInfoAtView> {

    public UserInfo mUserInfo;
    private UploadManager mUploadManager;

    public MyInfoAtPresenter(BaseActivity context) {
        super(context);
    }

    public void loadUserInfo() {
        mUserInfo = DBManager.getInstance().getUserInfo(UserCache.getId());
        if (mUserInfo != null) {
            Glide.with(mContext).load(mUserInfo.getPortraitUri()).centerCrop().into(getView().getIvHeader());
            getView().getOivName().setRightText(mUserInfo.getName());
            getView().getOivAccount().setRightText(mUserInfo.getUserId());
        }
    }

    public void setPortrait(ImageItem imageItem) {
        mContext.showWaitingDialog(UIUtils.getString(R.string.please_wait));
        //上传头像
        addSubscription(ApiRetrofit.getInstance().getQiNiuToken()
                .compose(RxSchedulers.<QiNiuTokenResponse>checkCode())
                .compose(RxSchedulers.<QiNiuTokenResponse>io_main())
                .subscribe(new BaseSubscriber<QiNiuTokenResponse>(qiNiuTokenResponse -> {
                    QiNiuTokenResponse.ResultEntity result = qiNiuTokenResponse.getResult();
                    if (result == null) {
                        uploadError(null);
                        return;
                    }
                    if (!isViewAttached()) {
                        mContext.hideWaitingDialog();
                        return;
                    }
                    if (mUploadManager == null)
                        mUploadManager = new UploadManager();
                    File imageFile = new File(imageItem.path);
                    String domain = result.getDomain();
                    String token = result.getToken();
                    //上传到七牛
                    mUploadManager.put(imageFile, null, token, (s, responseInfo, jsonObject) -> {
                        if (responseInfo.isOK()) {
                            String key = jsonObject.optString("key");
                            String imageUrl = "http://" + domain + "/" + key;
                            //修改自己服务器头像数据
                            addSubscription(ApiRetrofit.getInstance().setPortrait(imageUrl)
                                    .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                                    .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                                    .subscribe(new BaseSubscriber<BaseResponse<Void>>(response -> {
                                        Friend friend = DBManager.getInstance().getFriendById(UserCache.getId());
                                        if (friend != null) {
                                            friend.setPortraitUri(imageUrl);
                                            DBManager.getInstance().saveOrUpdateFriend(friend);
                                            DBManager.getInstance().updateGroupMemberPortraitUri(UserCache.getId(), imageUrl);
                                            if (isViewAttached()) {
                                                Glide.with(mContext).load(friend.getPortraitUri()).centerCrop().into(getView().getIvHeader());
                                                UIUtils.showToast(UIUtils.getString(R.string.set_success));
                                            }
                                            BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.CHANGE_INFO_FOR_ME);
                                            BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_CONVERSATIONS);
                                            BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_GROUP);
                                        }
                                    }, mContext::hideWaitingDialog) {
                                        @Override
                                        protected String resolveMessage(Throwable e) {
                                            return UIUtils.getString(R.string.set_fail);
                                        }
                                    }));
                        } else {
                            uploadError(null);
                        }
                    }, null);
                }) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.set_fail);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        //The token request is only the first step, so its failure has to close the dialog too
                        mContext.hideWaitingDialog();
                    }
                }));
    }

    private void uploadError(Throwable throwable) {
        if (!isViewAttached()) {
            return;
        }
        if (throwable != null)
            LogUtils.sf(throwable.getLocalizedMessage());
        mContext.hideWaitingDialog();
        UIUtils.showToast(UIUtils.getString(R.string.set_fail));
    }
}
