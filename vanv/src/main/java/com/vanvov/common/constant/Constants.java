package com.vanvov.common.constant;

import com.vanvov.common.utils.YmlUtil;

/**
 * 通用常量信息
 *
 * @author vanv
 */
public class Constants {
    private static final String PREFIX = YmlUtil.getPrefix();

    /**
     * http请求
     */
    public static final String HTTP = "http://";

    /**
     * https请求
     */
    public static final String HTTPS = "https://";

    /**
     * 通用成功标识
     */
    public static final String SUCCESS = "0";

    /**
     * 通用失败标识
     */
    public static final String FAIL = "1";

    /**
     * 登录成功
     */
    public static final String LOGIN_SUCCESS = "Success";

    /**
     * 注销
     */
    public static final String LOGOUT = "Logout";

    /**
     * 登录失败
     */
    public static final String LOGIN_FAIL = "Error";

    /**
     * 验证码有效期（分钟）
     */
    public static final Integer CAPTCHA_EXPIRATION = 2;

    /**
     * 入列通知
     */
    public static final String STASH_QUEUE_NOTIFY = PREFIX + "STASH_QUEUE_NOTIFY";

    /**
     * 刷图下发
     */
    public static final String SEND_QUEUE_NOTIFY = PREFIX + "SEND_QUEUE_NOTIFY";

    /**
     * 基站占用状态
     */
    public static final String BUSY_WHITE_NAME = "BUSY_WHITE_NAME_";

    /**
     * 令牌前缀
     */
    public static final String LOGIN_USER_KEY = "login_user_key";

    /**
     * 资源映射路径 前缀
     */
    public static final String RESOURCE_PREFIX = "/profile";

    /**
     * 映射文件名
     */
    public static final String LANGUAGE_MAP_NAME = "language";
}