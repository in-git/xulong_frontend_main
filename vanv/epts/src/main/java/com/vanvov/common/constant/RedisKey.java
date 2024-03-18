package com.vanvov.common.constant;

import com.vanvov.common.utils.YmlUtil;

/**
 * @description: 统一存放redis的key
 * @author: Mao
 * @create: 2021-06-08 15:19
 */
public class RedisKey {
    private static final String PREFIX = YmlUtil.getPrefix();

    /**
     * 验证码
     */
    public static final String CAPTCHA_CODE_KEY = PREFIX + "CAPTCHA_CODES:";

    /**
     * 登录用户
     */
    public static final String LOGIN_TOKEN_KEY = PREFIX + "LOGIN_TOKENS:";

    /**
     * 防重提交
     */
    public static final String REPEAT_SUBMIT_KEY = PREFIX + "REPEAT_SUBMIT:";

    /**
     * 没注册的基站上报信息
     */
    public static final String JSON_STATION_NEWS = PREFIX + "JSON_STATION_NEWS:";

    /**
     * 取消注册的基站(已删除但未断开连接)
     */

    public static final String JSON_STATION_DELETE = PREFIX + "JSON_STATION_DELETE:";

    /**
     * 离线基站
     */
    public static final String JSON_STATION_OFFLINE = PREFIX + "JSON_STATION_OFFLINE:";

    /**
     * 模版数据
     */
    public static final String JSON_REF_TEMPLATE_DATA = PREFIX + "JSON_REF_TEMPLATE_DATA:";

    /**
     * 价签下发任务数据
     */
    public static final String JSON_REF_PRICE_TAG_SEND_QUEUE = PREFIX + "JSON_REF_PRICE_TAG_SEND_QUEUE:";

    /**
     * 价签变频数据
     */
    public static final String JSON_REF_PRICE_TAG_DAILY_SIGNAL = PREFIX + "JSON_REF_PRICE_TAG_DAILY_SIGNAL:";

    /**
     * 价签下发流水计数
     */
    public static final String PRICE_TAG_SN_INCREMENT = PREFIX + "PRICE_TAG_SN_INCREMENT:";

    /**
     * 价签任务映射队列
     */
    public static final String PRICE_TAG_CALL_QUEUE_ID = PREFIX + "PRICE_TAG_CALL_QUEUE_ID:";

    /**
     * 队列映射价签任务
     */
    public static final String PRICE_TAG_REF_QUEUE_ID = PREFIX + "PRICE_TAG_REF_QUEUE_ID:";

    /**
     * 基站批量下发线程启用标识
     */
    public static final String GROUP_THREAD_ALIVE = PREFIX + "GROUP_THREAD_ALIVE:";

    /**
     * 任务启动
     */
    public static final String GROUP_TASK_RUN = PREFIX + "GROUP_TASK_RUN:";

    /**
     * 推图任务
     */
    public static final String GROUP_SEND_QUEUE = PREFIX + "GROUP_SEND_QUEUE:";

    /**
     * 超时推图任务
     */
    public static final String GROUP_RE_SEND_QUEUE = PREFIX + "GROUP_RE_SEND_QUEUE:";

    /**
     * 固件更新
     */
    public static final String GROUP_SEND_UPGRADE = PREFIX + "GROUP_SEND_UPGRADE:";

    /**
     * 闪灯
     */
    public static final String GROUP_SEND_LIGHT = PREFIX + "GROUP_SEND_LIGHT:";

    /**
     * 组网基站
     */
    public static final String GROUP_STATION_BELONG = PREFIX + "GROUP_STATION_BELONG:";

    /**
     * 基站白名单
     */
    public static final String GROUP_STATION_WHITE_RECV = PREFIX + "GROUP_STATION_WHITE_RECV:";

    /**
     * 在册名单
     */
    public static final String GROUP_STATION_WHITE_ENROLL = PREFIX + "GROUP_STATION_WHITE_ENROLL:";

    /**
     * 已接收在册名单
     */
    public static final String GROUP_STATION_WHITE_ENROLL_RECV = PREFIX + "GROUP_STATION_WHITE_ENROLL_RECV:";

    /**
     * 非在册名单推图任务
     */
    public static final String GROUP_NOT_ENROLL_QUEUE = PREFIX + "GROUP_NOT_ENROLL_QUEUE:";

    /**
     * 非在册名单升级任务
     */
    public static final String GROUP_NOT_ENROLL_UPGRADE = PREFIX + "GROUP_NOT_ENROLL_UPGRADE:";

    /**
     * 非在册名单闪灯任务
     */
    public static final String GROUP_NOT_ENROLL_LIGHT = PREFIX + "GROUP_NOT_ENROLL_LIGHT:";

    /**
     * 临时名单
     */
    public static final String GROUP_STATION_WHITE_IN_LIST = PREFIX + "GROUP_STATION_WHITE_IN_LIST:";

    /**
     * 基站上报的信号值
     */
    public static final String EACH_SIGNAL_FROM_STATION = PREFIX + "EACH_SIGNAL_FROM_STATION:";

    /**
     * 已使用基站值
     */
    public static final String EACH_STATION_IN_PRICE_TAG = PREFIX + "EACH_STATION_IN_PRICE_TAG:";

    /**
     * 已使用基站
     */
    public static final String EACH_STATION_IN_STATION = PREFIX + "EACH_STATION_IN_STATION:";
}