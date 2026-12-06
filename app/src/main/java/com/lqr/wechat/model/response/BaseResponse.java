package com.lqr.wechat.model.response;

/**
 * @创建者 GitLqr
 * @描述 接口通用响应，code 为 SUCCESS_CODE 时表示成功
 */
public class BaseResponse<T> implements IResponse {

    public static final int SUCCESS_CODE = 200;

    private int code;
    private T result;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }

    public boolean isSuccess() {
        return code == SUCCESS_CODE;
    }
}
