package com.lqr.wechat.model.response;


/**
 * Created by AMing on 15/12/22.
 * Company RongCloud
 */
public class CheckPhoneResponse implements IResponse {

    private int code;

    private boolean result;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }
}
