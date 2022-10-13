package com.vanvov.modules.template.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 模板中条形码配置信息的定义
 * @author: zsj
 * @date: Oct 12, 2022 Wed 17:47
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Data
public class BarcodeConfig implements Serializable {
    private static final long serialVersionUID = 5998405747528253654L;

    private int w;
    private int h;

    private boolean showText;

    private String bartext;

    private String lineColor;
    private String bgcolor;
}
