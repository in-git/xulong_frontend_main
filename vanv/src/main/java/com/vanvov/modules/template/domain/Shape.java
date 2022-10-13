package com.vanvov.modules.template.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板中Shape的定义
 * @author: zsj
 * @date: Oct 12, 2022 Wed 17:36
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Getter
@Setter
public class Shape extends Zone implements Serializable {
    private static final long serialVersionUID = -3332910473177493688L;

    private String text;
    private String textColor;

    private String fontFamily;
    private String fontSize;

    private boolean hasBorder;
    private int borderWidth;
    private String borderStyle;
    private String borderColor;
}
