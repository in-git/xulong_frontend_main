package com.vanvov.modules.template.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 预览模板的定义
 * @author: zsj
 * @date: Oct 12, 2022 Wed 17:32
 * @remark 用于模板模块的作图预览功能
 *  全面更改为在访问接口中使用操作对象来接收提交的数据
 */

@Data
public class PreviewingTemplate implements Serializable {
    private static final long serialVersionUID = -7628833960129671502L;

    private List<Zone> templateList;
    private Stage stage;
}
