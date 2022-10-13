package com.vanvov.modules.template.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板内嵌区域Bean
 * @author: zsj
 * @date: Oct 12, 2022 Wed 12:06
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Getter
@Setter
@EqualsAndHashCode(of={"id"})
public class Zone implements Serializable {
    private static final long serialVersionUID = -5127518347571877225L;

    private String id;

    private String type;

    private int w;
    private int h;
    private int x;
    private int y;

    private String bgcolor;

    private int z; //图层顺序（数字越大，越在上层）

    private boolean show; //暂定含义：是否显示

    private String desc;
}
