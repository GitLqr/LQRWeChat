package com.lqr.wechat.manager;

import com.lqr.wechat.api.ApiRetrofit;
import com.lqr.wechat.db.DBManager;
import com.lqr.wechat.model.cache.UserCache;

import io.rong.imlib.RongIMClient;

public final class AccountManager {

    private AccountManager() {
    }

    public static void logout() {
        DBManager.getInstance().deleteAllUserInfo();
        UserCache.clear();
        ApiRetrofit.getInstance().clearCookies();
        ApiRetrofit.getInstance().clearResponseCache();
        RongIMClient.getInstance().logout();
    }
}
