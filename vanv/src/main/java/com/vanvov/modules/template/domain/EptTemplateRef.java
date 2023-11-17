package com.vanvov.modules.template.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/17
 */
@NoArgsConstructor
@Data
@TableName("ept_template_ref")
public class EptTemplateRef implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主模板ID
     */
    private Long templateId;
    /**
     * 关联模版ID
     */
    private Long templateRefId;
    /**
     * 字段名称
     */
    private String templateRefName;
}
