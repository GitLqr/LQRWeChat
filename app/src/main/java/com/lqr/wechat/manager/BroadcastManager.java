package com.lqr.wechat.manager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Parcelable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @创建者 GitLqr
 * @描述 广播管理
 */
public class BroadcastManager {

    /**
     * Extra carrying a Parcelable, see {@link #sendBroadcast(String, Parcelable)}
     */
    public static final String EXTRA_RESULT = "result";

    /**
     * Extra carrying a String, see {@link #sendBroadcast(String, String)}
     */
    public static final String EXTRA_STRING = "String";

    private Context mContext;
    private static volatile BroadcastManager mInstance;
    //One action can have several receivers: two instances of the same page register
    //for the same action, and both of them have to be kept and unregistered later
    private Map<String, List<BroadcastReceiver>> mReceiverMap;

    private BroadcastManager(Context context) {
        mContext = context.getApplicationContext();
        mReceiverMap = new HashMap<>();
    }

    public static BroadcastManager getInstance(Context context) {
        if (mInstance == null) {
            synchronized (BroadcastManager.class) {
                if (mInstance == null)
                    mInstance = new BroadcastManager(context);
            }
        }
        return mInstance;
    }

    /**
     * 添加
     */
    public void register(String action, BroadcastReceiver receiver) {
        if (action == null || receiver == null) {
            return;
        }
        List<BroadcastReceiver> receivers = mReceiverMap.get(action);
        if (receivers == null) {
            receivers = new ArrayList<>();
            mReceiverMap.put(action, receivers);
        }
        if (receivers.contains(receiver)) {
            //Registering the same receiver twice would leave a copy nobody can release
            return;
        }
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(action);
            LocalBroadcastManager.getInstance(mContext).registerReceiver(receiver, filter);
        } catch (Exception e) {
            e.printStackTrace();
            if (receivers.isEmpty()) {
                mReceiverMap.remove(action);
            }
            return;
        }
        receivers.add(receiver);
    }

    /**
     * 发送广播
     *
     * @param action 唯一码
     */
    public void sendBroadcast(String action) {
        sendBroadcast(action, "");
    }

    public void sendBroadcast(String action, Parcelable obj) {
        Intent intent = new Intent();
        intent.setAction(action);
        intent.putExtra(EXTRA_RESULT, obj);
        LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
    }

    /**
     * 发送参数为 String 的数据广播
     *
     * @param action
     * @param s
     */
    public void sendBroadcast(String action, String s) {
        Intent intent = new Intent();
        intent.setAction(action);
        intent.putExtra(EXTRA_STRING, s);
        LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
    }


    /**
     * 销毁该 action 下的所有广播
     *
     * @param action
     */
    public void unregister(String action) {
        if (action == null) {
            return;
        }
        List<BroadcastReceiver> receivers = mReceiverMap.remove(action);
        if (receivers == null) {
            return;
        }
        for (BroadcastReceiver receiver : receivers) {
            unregisterQuietly(receiver);
        }
    }

    /**
     * 只销毁指定的 receiver，同一 action 下的其他 receiver 不受影响
     */
    public void unregister(String action, BroadcastReceiver receiver) {
        if (action == null || receiver == null) {
            return;
        }
        List<BroadcastReceiver> receivers = mReceiverMap.get(action);
        if (receivers == null || !receivers.remove(receiver)) {
            return;
        }
        unregisterQuietly(receiver);
        if (receivers.isEmpty()) {
            mReceiverMap.remove(action);
        }
    }

    private void unregisterQuietly(BroadcastReceiver receiver) {
        try {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(receiver);
        } catch (IllegalArgumentException e) {
            //Already unregistered, nothing left to do
        }
    }
}
