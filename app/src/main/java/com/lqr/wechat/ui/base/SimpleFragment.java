package com.lqr.wechat.ui.base;

public abstract class SimpleFragment extends BaseFragment<Object, BasePresenter<Object>> {

    @Override
    protected BasePresenter<Object> createPresenter() {
        return null;
    }
}
