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
     * 取消注册的基站(已删除但未断开连接)
     */

    public static final String STATION_DELETE = PREFIX + "station_delete:";

    /**
     * 下发队列
     */
    public static final String QUEUE_CACHE = PREFIX + "queue_cache:";

    /**
     * 已下发
     */
    public static final String TAG_COUNT_SVR = PREFIX + "tag_count_svr:";

    /**
     * 已刷新
     */
    public static final String TAG_COUNT_RECEIVE = PREFIX + "tag_count_rev:";

    /**
     * 价签映射队列
     */
    public static final String TAG_QUEUE = PREFIX + "tag_queue:";

    /**
     * 队列映射价签
     */
    public static final String QUEUE_TAG = PREFIX + "queue_tag:";

    /**
     * 模版数据
     */
    public static final String TEMPLATE_CACHE = PREFIX + "template_cache";

    /**
     * 价签计数列表
     */
    public static final String TAG_SET = PREFIX + "tag_set";

    /**
     * 价签名单
     */
    public static final String TAG_LIST = PREFIX + "tag_white_list";

    /**
     * 最后下发时间
     */
    public static final String TAG_COUNT_SVR_TM = PREFIX + "tag_count_svr_tm:";
}