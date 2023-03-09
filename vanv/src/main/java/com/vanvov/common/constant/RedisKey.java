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
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = PREFIX + "captcha_codes:";

    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = PREFIX + "login_tokens:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = PREFIX + "repeat_submit:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = PREFIX + "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = PREFIX + "sys_dict:";

    /**
     * 价签变化 cache key
     */
    public static final String PRICE_TAG_CHANGE = PREFIX + "price_tag_change:";

    /**
     * 没注册的基站上报信息
     */
    public static final String STATION_NEWS = PREFIX + "station_news:";
    /**
     * 模版数据
     */
    public static final String TEMPLATE_CACHE = PREFIX + "template_cache:";
    /**
     * 下发队列
     */
    public static final String QUEUE_CACHE = PREFIX + "queue_cache:";

    /**
     * 价签消息推送次数
     */
    public static final String TAG_COUNT = PREFIX + "count_tag:";

    /**
     * 价签推送成功次数
     */
    public static final String TAG_FLUSHING = PREFIX + "count_tag_flushing:";

    /**
     * 价签下发刷新次数
     */
    public static final String TAG_FLUSHED = PREFIX + "count_tag_flushed:";

    /**
     * 主题任务ID
     */
    public static final String TAG_FUNC_SN = PREFIX + "count_tag_sn:";

    /**
     * 前端redis
     */
    public static final String CLIENT_REDIS = PREFIX + "client_redis:";
}