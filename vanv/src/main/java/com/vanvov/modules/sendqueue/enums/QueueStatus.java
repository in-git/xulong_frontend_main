package com.vanvov.modules.sendqueue.enums;

/**
 * @description: 刷新状态
 * @author: Mao
 * @create: 2021-10-12 14:38
 */
public enum QueueStatus {
    /**
     * 待更新
     */
    TODO("1"),
    /**
     * 更新中
     */
    UPDATING("2"),
    /**
     * 已更新
     */
    UPDATED("3"),
    /**
     * 已过期
     */
    OVERDUE("4"),
    /**
     * 已删除
     */
    DELETED("5"),
    /**
     * 已推送
     */
    SENDING("6");

    private final String val;

    public String getVal() {
        return val;
    }

    QueueStatus(String val) {
        this.val = val;
    }
}
