package com.lqr.wechat.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.util.TypeUtils;

/**
 * @创建者 GitLqr
 * @描述 json管理器(fastjson)
 */
public class JsonManager {

    static {
        TypeUtils.compatibleWithJavaBean = true;
    }

    /**
     * 将json字符串转换成java对象
     *
     * @param json
     * @param cls
     * @return
     * @throws JSONException when the json cannot be parsed
     */
    public static <T> T jsonToBean(String json, Class<T> cls) throws JSONException {
        return JSON.parseObject(json, cls);
    }

    /**
     * 将bean对象转化成json字符串
     *
     * @param obj
     * @return
     * @throws JSONException when the bean cannot be serialised
     */
    public static String beanToJson(Object obj) throws JSONException {
        return JSON.toJSONString(obj);
    }

}
