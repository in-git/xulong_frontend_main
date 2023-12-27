package com.vanvov.modules.common.domain;

import cn.hutool.core.lang.Snowflake;
import com.vanvov.common.enums.TriggerType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 渲染参数
 * @date 2023/9/12
 */
@NoArgsConstructor
@Getter
@Setter
public class ModuleConfigure {
    private final static Snowflake snowflake = new Snowflake(1, 2);
    /**
     * 触发类型
     */
    private TriggerType trigger;
    /**
     * 分组标识
     */
    private String batchName;
    /**
     * 变价 (0还原 1变价)
     */
    private String type;
    /**
     * 选择模版
     */
    private Map<Long, Long> template;
    /**
     * 变价属性
     */
    private Map<String, Map<String, String>> fields;

    /**
     * 商品触发集合
     */
    private Set<Long> sets;

    /**
     * 商品更新触发下发
     */
    private boolean isProduct;

    public String getType() {
        return type == null ? "0" : type;
    }

    public Map<String, Map<String, String>> getFields() {
        return fields == null ? new HashMap<>() : fields;
    }

    public ModuleConfigure(TriggerType trigger) {
        this.trigger = trigger;
        this.batchName = snowflake.nextIdStr();
    }

    public boolean isProduct() {
        return TriggerType.GOODS_UPDATE.equals(trigger) || TriggerType.TIMER_UPDATE.equals(trigger);
    }
}