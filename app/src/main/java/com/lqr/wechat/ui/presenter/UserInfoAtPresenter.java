package com.lqr.wechat.ui.presenter;

import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.api.BaseSubscriber;
import com.lqr.wechat.api.RxSchedulers;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.manager.BroadcastManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.message.DeleteContactMessage;
import com.lqr.wechat.model.response.BaseResponse;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.ui.view.IUserInfoAtView;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;

import io.rong.imlib.RongIMClient;
import io.rong.imlib.model.Conversation;
import io.rong.imlib.model.Message;
import rx.Observable;

public class UserInfoAtPresenter extends BasePresenter<IUserInfoAtView> {

    private final String mUserId;
    private boolean mDeleting;

    public UserInfoAtPresenter(BaseActivity context, String userId) {
        super(context);
        mUserId = userId;
    }

    public void deleteFriend() {
        if (mDeleting) {
            return;
        }
        mDeleting = true;
        if (isViewAttached()) {
            getView().setDeleteEnabled(false);
        }

        addSubscription(ApiRetrofit.getInstance().deleteFriend(mUserId)
                .compose(RxSchedulers.<BaseResponse<Void>>checkCode())
                .compose(RxSchedulers.<BaseResponse<Void>>io_main())
                .flatMap(response -> {
                    mContext.hideMaterialDialog();
                    return clearPrivateConversation(mUserId);
                })
                .subscribe(new BaseSubscriber<Boolean>(ignored -> {
                    RongIMClient.getInstance().removeConversation(Conversation.ConversationType.PRIVATE, mUserId, null);
                    DeleteContactMessage message = DeleteContactMessage.obtain(UserCache.getId());
                    RongIMClient.getInstance().sendMessage(
                            Message.obtain(mUserId, Conversation.ConversationType.PRIVATE, message), "", "", null, null);
                    DBManager.getInstance().deleteFriendById(mUserId);
                    UIUtils.showToast(UIUtils.getString(R.string.delete_success));
                    BroadcastManager.getInstance(mContext).sendBroadcast(AppConst.UPDATE_FRIEND);
                    mContext.finish();
                }, () -> {
                    mContext.hideMaterialDialog();
                    mDeleting = false;
                    if (isViewAttached()) {
                        getView().setDeleteEnabled(true);
                    }
                }) {
                    @Override
                    protected String resolveMessage(Throwable e) {
                        return UIUtils.getString(R.string.delete_fail);
                    }
                }));
    }

    private Observable<Boolean> clearPrivateConversation(String userId) {
        return findPrivateConversation(userId)
                .flatMap(ignored -> clearMessages(userId))
                // The server deletion already succeeded; failed IM cleanup must not keep the local state stale.
                .onErrorReturn(ignored -> Boolean.FALSE);
    }

    private Observable<Object> findPrivateConversation(String userId) {
        return Observable.create(subscriber ->
                RongIMClient.getInstance().getConversation(Conversation.ConversationType.PRIVATE, userId,
                        new RongIMClient.ResultCallback<Conversation>() {
                            @Override
                            public void onSuccess(Conversation conversation) {
                                if (subscriber.isUnsubscribed()) {
                                    return;
                                }
                                subscriber.onNext(new Object());
                                subscriber.onCompleted();
                            }

                            @Override
                            public void onError(RongIMClient.ErrorCode errorCode) {
                                LogUtils.e("get conversation failed: " + errorCode);
                                if (!subscriber.isUnsubscribed()) {
                                    subscriber.onError(new IllegalStateException("get conversation failed"));
                                }
                            }
                        }));
    }

    private Observable<Boolean> clearMessages(String userId) {
        return Observable.create(subscriber ->
                RongIMClient.getInstance().clearMessages(Conversation.ConversationType.PRIVATE, userId,
                        new RongIMClient.ResultCallback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean cleared) {
                                if (subscriber.isUnsubscribed()) {
                                    return;
                                }
                                subscriber.onNext(Boolean.TRUE);
                                subscriber.onCompleted();
                            }

                            @Override
                            public void onError(RongIMClient.ErrorCode errorCode) {
                                LogUtils.e("clear messages failed: " + errorCode);
                                if (!subscriber.isUnsubscribed()) {
                                    subscriber.onError(new IllegalStateException("clear messages failed"));
                                }
                            }
                        }));
    }
}
