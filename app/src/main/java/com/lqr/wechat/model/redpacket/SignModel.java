package com.lqr.wechat.model.redpacket;

/**
 * @创建者 GitLqr
 * @描述 云账户签名模型
 */

public class SignModel {

    public String partner;

    public String user_id;

    public String timestamp;

    public String sign;

    public String reg_hongbao_user;

    @Override
    public String toString() {
        //The sign is a credential for the red packet SDK, it must not end up in a log
        return "SignModel{" +
                "partner='" + partner + '\'' +
                ", user_id='" + user_id + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", sign='" + maskSign() + '\'' +
                ", reg_hongbao_user='" + reg_hongbao_user + '\'' +
                '}';
    }

    private String maskSign() {
        return sign == null || sign.length() == 0 ? "" : "***";
    }
}
