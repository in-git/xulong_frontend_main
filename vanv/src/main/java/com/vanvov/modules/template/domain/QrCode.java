package com.vanvov.modules.template.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板中二维码的定义
 * @author: zsj
 * @date: Oct 13, 2022 Thu 8:45
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Getter
@Setter
public class QrCode extends Zone implements Serializable {
    private static final long serialVersionUID = -5035271401426972335L;

    private String src; //图片来源

    private String preview; //Base64格式（Data URI）

    private boolean hasBorder;

    private QrConfig qrConfig; //配置详情
}
