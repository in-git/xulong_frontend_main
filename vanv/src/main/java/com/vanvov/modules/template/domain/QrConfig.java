package com.vanvov.modules.template.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 模板中二维码配置信息的定义
 * @author: zsj
 * @date: Oct 13, 2022 Thu 8:40
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Data
public class QrConfig implements Serializable {
    private static final long serialVersionUID = -3042827737203174416L;

    private String text;

    private int size;

    private String bgcolor;
    private String textColor;

    private int margin;
    private String errorCorrectionLevel;
}
