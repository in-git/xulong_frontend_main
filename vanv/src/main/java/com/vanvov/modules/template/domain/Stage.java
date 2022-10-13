package com.vanvov.modules.template.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板的Stage定义
 * @author: zsj
 * @date: Oct 12, 2022 Wed 17:22
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Getter
@Setter
@EqualsAndHashCode(of = {"id"})
public class Stage implements Serializable {
    private static final long serialVersionUID = 6946151662215544004L;

    private Long id;

    private String name;

    private int w;
    private int h;

    private Long resolution; //模板分辨率
    private String deviceColor;

    private float scale;
    private String imgSrc;
}
