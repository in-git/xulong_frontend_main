package com.vanvov.modules.sendqueue.vo;

import com.vanvov.modules.common.annotation.TimeZone;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/16
 */
@NoArgsConstructor
@Getter
@Setter
public class SendQueueGroup {
    /**
     * 总数
     */
    private Integer total;

    /**
     * 已完成
     */
    private Integer suc;

    /**
     * 失败数
     */
    private Integer timeout;

    /**
     * 等待数
     */
    private Integer wait;

    /**
     * 创建时间
     */
    @TimeZone
    private Date createTime;

    /**
     * 完成时间
     */
    @TimeZone
    private Date doneTime;

    /**
     * 批次
     */
    private String batchName;

    /**
     * 下发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    private String triggerType;

    /**
     *
     */
    private String triggerDesc;

    /**
     * 门店ID
     */
    private Long deptId;

    /**
     * 门店
     */
    private String storeName;

    public Integer getWait() {
        if (total == null || total == 0) {
            return 0;
        }
        return total - (suc == null || suc == 0 ? 0 : suc) - (timeout == null || timeout == 0 ? 0 : timeout);
    }
}