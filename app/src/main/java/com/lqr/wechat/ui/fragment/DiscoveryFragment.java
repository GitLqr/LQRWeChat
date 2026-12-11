package com.lqr.wechat.ui.fragment;

import com.lqr.optionitemview.OptionItemView;
import com.lqr.wechat.R;
import com.lqr.wechat.app.AppConst;
import com.lqr.wechat.ui.activity.MainActivity;
import com.lqr.wechat.ui.activity.ScanActivity;
import com.lqr.wechat.ui.activity.WebViewActivity;
import com.lqr.wechat.ui.base.SimpleFragment;

import butterknife.Bind;

/**
 * @创建者 GitLqr
 * @描述 发现界面
 */
public class DiscoveryFragment extends SimpleFragment {

    @Bind(R.id.oivScan)
    OptionItemView mOivScan;
    @Bind(R.id.oivShop)
    OptionItemView mOivShop;
    @Bind(R.id.oivGame)
    OptionItemView mOivGame;

    @Override
    public void initListener() {
        mOivScan.setOnClickListener(v -> ((MainActivity) getActivity()).jumpToActivity(ScanActivity.class));
        mOivShop.setOnClickListener(v -> WebViewActivity.start(getActivity(), AppConst.WeChatUrl.JD));
        mOivGame.setOnClickListener(v -> WebViewActivity.start(getActivity(), AppConst.WeChatUrl.GAME));
    }

    @Override
    protected int provideContentViewId() {
        return R.layout.fragment_discovery;
    }
}
