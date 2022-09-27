package com.vanvov.modules.template.domain;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Description: 模板内嵌区域Bean
 * @author: zsj
 * @date: Sep 14, 2022 Wed 13:58
 * @remark 用于模板模块的作图预览功能
 */

@Getter
@Setter
@EqualsAndHashCode(of={"id"})
public class EmbeddedRegion implements Serializable {
    private static final long serialVersionUID = 1145674320954174844L;

    private String id;

    @JSONField(name = "class")
    private String shapeClass;
    @JSONField(name = "w")
    private int width;
    @JSONField(name = "h")
    private int height;
    @JSONField(name = "x")
    private int offsetX;
    @JSONField(name = "y")
    private int offsetY;
    @JSONField(name = "bgcolor")
    private String bgColor;

    private String fontFamily;
    private String fontSize;

    private boolean hasBorder;
    private int borderWidth;
    private String borderColor;
    private int borderRadius; //圆角的弧度

    private String text;
    private String textColor;

    @JSONField(name = "z")
    private int zOrder; //图层顺序（数字越大，越在上层）

    @JSONField(name = "barcodeConfig")
    private JSONObject jsonBarcode;

    @JSONField(name = "qrConfig")
    private JSONObject jsonQrcode;
}
