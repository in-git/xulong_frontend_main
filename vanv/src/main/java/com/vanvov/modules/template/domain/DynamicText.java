package com.vanvov.modules.template.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板中动态文本的定义
 * @author: zsj
 * @date: Oct 13, 2022 Thu 8:54
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Getter
@Setter
public class DynamicText extends Zone implements Serializable {
    private static final long serialVersionUID = 4124076873613998259L;

    private String text;
    private String textColor;

    private String fieldId;
    private String fieldCode;
    private String fieldName;
    private String remark;

    private String fontFamily;
    private String fontStyle;
    private String fontSize;

    private boolean hasBorder;
}
