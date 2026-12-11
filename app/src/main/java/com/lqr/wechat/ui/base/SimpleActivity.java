package com.lqr.wechat.ui.base;

public abstract class SimpleActivity extends BaseActivity<Object, BasePresenter<Object>> {

    @Override
    protected BasePresenter<Object> createPresenter() {
        return null;
    }
}
