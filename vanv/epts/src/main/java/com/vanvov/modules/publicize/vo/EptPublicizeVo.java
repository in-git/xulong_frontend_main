package com.vanvov.modules.publicize.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 广告投放视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("广告投放视图对象")
public class EptPublicizeVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    private Long id;

    /**
     * 广告名称
     */
    @FieldExecuteAttr(required = "广告名称不能为空")
    @ExcelProperty("广告名称")
    private String name;

    /**
     * 广告尺寸
     */
    @FieldExecuteAttr(required = "广告尺寸不能为空")
    @ExcelProperty("广告尺寸")
    private String publicizeSize;

    /**
     * 投放素材
     */
    private JSONArray materials;

    /**
     * 内容大小
     */
    @ExcelProperty(value = "内容大小", converter = CustomLongConverter.class)
    private Long materialsBytes;

    /**
     * 目标类型(0选择设备 1分组设备 2全部设备)
     */
    @FieldExecuteAttr(required = "目标类型不能为空")
    @ExcelProperty("目标类型(0选择设备 1分组设备 2全部设备)")
    private String type;

    /**
     * 时区
     */
    @ExcelProperty("时区")
    private String timeZone;

    /**
     * 触发类型(0单次 1每天 2自定义日期 3星期)
     */
    @ExcelProperty("触发类型")
    private String timeType;

    /**
     * 星期
     */
    @ExcelProperty("星期")
    private String week;


    /**
     * 投放对象
     */
    private JSONArray objects;

    /**
     * 投放时间
     */
    private JSONArray publishTime;

    /**
     * 投放状态
     */
    @ExcelProperty("投放状态")
    private String publishStatus;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

}
