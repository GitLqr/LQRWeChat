package com.lqr.wechat.util;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.provider.Settings;

/**
 * @创建者 GitLqr
 * @描述 跟网络相关的工具类
 */
public class NetUtils {

    private NetUtils() {
        /* cannot be instantiated */
        throw new UnsupportedOperationException("cannot be instantiated");
    }

    /**
     * 判断当前网络是否可以上网并吐司提醒
     */
    public static boolean isConnectedAndToast(Context context) {
        boolean flag = isNetworkAvailable(context);
        if (!flag) {
            UIUtils.showToast("请检查网络状态");
        }
        return flag;
    }

    /**
     * 判断网络是否可用
     */
    public static boolean isNetworkAvailable(Context context) {
        NetworkInfo info = getActiveNetworkInfo(context);
        //没有网络时 getActiveNetworkInfo 返回 null，不能直接调用它的方法
        return info != null && info.isConnected();
    }

    /**
     * 判断是否是wifi连接
     */
    public static boolean isWifi(Context context) {
        NetworkInfo info = getActiveNetworkInfo(context);
        return info != null && info.getType() == ConnectivityManager.TYPE_WIFI;
    }

    /**
     * 打开网络设置界面
     */
    public static void openSetting(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            activity.startActivityForResult(
                    new Intent(Settings.ACTION_WIRELESS_SETTINGS), 0);
        } catch (ActivityNotFoundException e) {
            //部分 ROM 没有单独的无线设置页，退回到系统设置首页
            activity.startActivityForResult(new Intent(Settings.ACTION_SETTINGS), 0);
        }
    }

    private static NetworkInfo getActiveNetworkInfo(Context context) {
        if (context == null) {
            return null;
        }
        ConnectivityManager cm = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return null;
        }
        return cm.getActiveNetworkInfo();
    }

}
