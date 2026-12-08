package com.lqr.wechat.ui.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.lqr.optionitemview.OptionItemView;
import com.lqr.wechat.R;
import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.app.IntentKeys;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.db.model.Friend;
import com.lqr.wechat.manager.BroadcastManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.message.DeleteContactMessage;
import com.lqr.wechat.ui.base.BaseActivity;
import com.lqr.wechat.ui.base.BasePresenter;
import com.lqr.wechat.util.LogUtils;
import com.lqr.wechat.util.UIUtils;

import butterknife.Bind;
import io.rong.imlib.RongIMClient;
import io.rong.imlib.model.Conversation;
import io.rong.imlib.model.Message;
import io.rong.imlib.model.UserInfo;
import rx.android.schedulers.AndroidSchedulers;
import rx.schedulers.Schedulers;

/**
 * @创建者 GitLqr
 * @描述 用户信息界面
 */
public class UserInfoActivity extends BaseActivity {

    public static void start(Context context, UserInfo userInfo) {
        Intent intent = new Intent(context, UserInfoActivity.class);
        intent.putExtra(IntentKeys.USER_INFO, userInfo);
        context.startActivity(intent);
    }

    UserInfo mUserInfo;

    @Bind(R.id.ibToolbarMore)
    ImageButton mIbToolbarMore;

    @Bind(R.id.ivHeader)
    ImageView mIvHeader;
    @Bind(R.id.tvName)
    TextView mTvName;
    @Bind(R.id.ivGender)
    ImageView mIvGender;
    @Bind(R.id.tvAccount)
    TextView mTvAccount;
    @Bind(R.id.tvNickName)
    TextView mTvNickName;
    @Bind(R.id.tvArea)
    TextView mTvArea;
    @Bind(R.id.tvSignature)
    TextView mTvSignature;

    @Bind(R.id.oivAliasAndTag)
    OptionItemView mOivAliasAndTag;
    @Bind(R.id.llArea)
    LinearLayout mLlArea;
    @Bind(R.id.llSignature)
    LinearLayout mLlSignature;

    @Bind(R.id.btnCheat)
    Button mBtnCheat;
    @Bind(R.id.btnAddToContact)
    Button mBtnAddToContact;

    @Bind(R.id.rlMenu)
    RelativeLayout mRlMenu;
    @Bind(R.id.svMenu)
    ScrollView mSvMenu;
    @Bind(R.id.oivAlias)
    OptionItemView mOivAlias;
    @Bind(R.id.oivDelete)
    OptionItemView mOivDelete;
    private Friend mFriend;

    @Override
    public void init() {
        Intent intent = getIntent();
        mUserInfo = intent == null ? null : intent.getParcelableExtra(IntentKeys.USER_INFO);
        if (mUserInfo == null) {
            finish();
            return;
        }
        registerBR();
    }

    @Override
    public void initView() {
        if (mUserInfo == null) {
            finish();
            return;
        }

        mIbToolbarMore.setVisibility(View.VISIBLE);
    }

    @Override
    public void initData() {
        mFriend = DBManager.getInstance().getFriendById(mUserInfo.getUserId());
        Glide.with(this).load(DBManager.getInstance().getPortraitUri(mUserInfo)).centerCrop().into(mIvHeader);
        mTvAccount.setText(UIUtils.getString(R.string.my_chat_account, mUserInfo.getUserId()));
        mTvName.setText(mUserInfo.getName());
        mTvNickName.setText("");
        mTvNickName.setVisibility(View.INVISIBLE);
        mBtnCheat.setVisibility(View.VISIBLE);
        mBtnAddToContact.setVisibility(View.GONE);
        mOivAliasAndTag.setVisibility(View.VISIBLE);
        mLlArea.setVisibility(View.VISIBLE);
        mLlSignature.setVisibility(View.VISIBLE);

        if (mFriend == null) {//陌生人
            mBtnCheat.setVisibility(View.GONE);
            mBtnAddToContact.setVisibility(View.VISIBLE);
            mTvNickName.setVisibility(View.INVISIBLE);
        } else {
            if (DBManager.getInstance().isMe(mFriend.getUserId())) {//我
                mTvNickName.setVisibility(View.INVISIBLE);
                mOivAliasAndTag.setVisibility(View.GONE);
                mLlArea.setVisibility(View.GONE);
                mLlSignature.setVisibility(View.GONE);
            } else if (DBManager.getInstance().isMyFriend(mFriend.getUserId())) {//我的朋友
                String alias = mFriend.getDisplayName();
                boolean hasAlias = !TextUtils.isEmpty(alias);
                mTvName.setText(hasAlias ? alias : mFriend.getName());
                mTvNickName.setVisibility(hasAlias ? View.VISIBLE : View.INVISIBLE);
                if (hasAlias) {
                    mTvNickName.setText(UIUtils.getString(R.string.nickname_colon, mFriend.getName()));
                }
            } else {//陌生人
                mBtnCheat.setVisibility(View.GONE);
                mBtnAddToContact.setVisibility(View.VISIBLE);
                mTvNickName.setVisibility(View.INVISIBLE);
            }
        }
    }

    @Override
    public void initListener() {
        mIbToolbarMore.setOnClickListener(v -> showMenu());
        mOivAliasAndTag.setOnClickListener(v -> jumpToSetAlias());

        mBtnCheat.setOnClickListener(v -> {
            SessionActivity.start(this, mUserInfo.getUserId(), SessionActivity.SESSION_TYPE_PRIVATE);
            finish();
        });

        mBtnAddToContact.setOnClickListener(v -> {
            //跳转到写附言界面
            Intent intent = new Intent(UserInfoActivity.this, PostScriptActivity.class);
            intent.putExtra(IntentKeys.USER_ID, mUserInfo.getUserId());
            jumpToActivity(intent);
        });

        mRlMenu.setOnClickListener(v -> hideMenu());

        mOivAlias.setOnClickListener(v -> {
            jumpToSetAlias();
            hideMenu();
        });
        mOivDelete.setOnClickListener(v -> {
            hideMenu();
            showMaterialDialog(UIUtils.getString(R.string.delete_contact),
                    UIUtils.getString(R.string.delete_contact_content, mUserInfo.getName()),
                    UIUtils.getString(R.string.delete),
                    UIUtils.getString(R.string.cancel),
                    v1 -> ApiRetrofit.getInstance()
                            .deleteFriend(mUserInfo.getUserId())
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(deleteFriendResponse -> {
                                hideMaterialDialog();
                                if (deleteFriendResponse != null && deleteFriendResponse.isSuccess()) {
                                    RongIMClient.getInstance().getConversation(Conversation.ConversationType.PRIVATE, mUserInfo.getUserId(), new RongIMClient.ResultCallback<Conversation>() {
                                        @Override
                                        public void onSuccess(Conversation conversation) {
                                            RongIMClient.getInstance().clearMessages(Conversation.ConversationType.PRIVATE, mUserInfo.getUserId(), new RongIMClient.ResultCallback<Boolean>() {
                                                @Override
                                                public void onSuccess(Boolean aBoolean) {
                                                    RongIMClient.getInstance().removeConversation(Conversation.ConversationType.PRIVATE, mUserInfo.getUserId(), null);
                                                }

                                                @Override
                                                public void onError(RongIMClient.ErrorCode errorCode) {

                                                }
                                            });
                                        }

                                        @Override
                                        public void onError(RongIMClient.ErrorCode errorCode) {

                                        }
                                    });
                                    //通知对方被删除(把我的id发给对方)
                                    DeleteContactMessage deleteContactMessage = DeleteContactMessage.obtain(UserCache.getId());
                                    RongIMClient.getInstance().sendMessage(Message.obtain(mUserInfo.getUserId(), Conversation.ConversationType.PRIVATE, deleteContactMessage), "", "", null, null);
                                    DBManager.getInstance().deleteFriendById(mUserInfo.getUserId());
                                    UIUtils.showToast(UIUtils.getString(R.string.delete_success));
                                    BroadcastManager.getInstance(UserInfoActivity.this).sendBroadcast(AppConst.UPDATE_FRIEND);
                                    finish();
                                } else {
                                    UIUtils.showToast(UIUtils.getString(R.string.delete_fail));
                                }
                            }, this::loadError)
                    , v2 -> hideMaterialDialog());
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unRegisterBR();
    }

    private void loadError(Throwable throwable) {
        hideMaterialDialog();
        LogUtils.sf(throwable.getLocalizedMessage());
    }

    private void jumpToSetAlias() {
        Intent intent = new Intent(this, SetAliasActivity.class);
        intent.putExtra(IntentKeys.USER_ID, mUserInfo.getUserId());
        jumpToActivity(intent);
    }

    private void showMenu() {
        mRlMenu.setVisibility(View.VISIBLE);
        TranslateAnimation ta = new TranslateAnimation(Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 1, Animation.RELATIVE_TO_SELF, 0);
        ta.setDuration(AppConst.Delay.ANIMATION);
        mSvMenu.startAnimation(ta);
    }

    private void hideMenu() {
        TranslateAnimation ta = new TranslateAnimation(Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 1);
        ta.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mRlMenu.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        ta.setDuration(AppConst.Delay.ANIMATION);
        mSvMenu.startAnimation(ta);
    }

    private void registerBR() {
        BroadcastManager.getInstance(this).register(AppConst.CHANGE_INFO_FOR_USER_INFO, new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                UserInfo userInfo = DBManager.getInstance().getUserInfo(mUserInfo.getUserId());
                if (userInfo != null) {
                    mUserInfo = userInfo;
                }
                initData();
            }
        });
    }

    private void unRegisterBR() {
        BroadcastManager.getInstance(this).unregister(AppConst.CHANGE_INFO_FOR_USER_INFO);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.activity_user_info;
    }
}
