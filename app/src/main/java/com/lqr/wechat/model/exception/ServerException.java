package com.lqr.wechat.model.exception;

import com.lqr.wechat.R;
import com.lqr.wechat.util.UIUtils;

/**
 * @创建者 GitLqr
 * @描述 服务器异常
 */
public class ServerException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel for exceptions created from a ready-made message instead of a business code.
     */
    public static final int NO_CODE = -1;

    private final int code;

    public ServerException(int errorCode) {
        this(errorCode, UIUtils.getString(R.string.error_code) + errorCode);
    }

    public ServerException(String message) {
        this(NO_CODE, message);
    }

    public ServerException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
