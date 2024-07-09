package com.vanvov.modules.app.vo;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: APP版本信息视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("APP版本信息视图对象")
public class EptAppVersionVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 版本名称
     */
    private String name;

    /**
     * A版本号
     */
    @FieldExecuteAttr(required = "版本号不能为空")
    private Long version;

    /**
     * 文件大小
     */
    @FieldExecuteAttr
    private Long bytes;

    /**
     * 链接地址
     */
    @FieldExecuteAttr(required = "链接地址不能为空")
    private String uri;

    /**
     * 平台类型(0 Android 1 IOS)
     */
    @FieldExecuteAttr(required = "平台类型不能为空")
    private String platform;

    /**
     * 强制更新 (Y是 N否)
     */
    private String forceUpdate;

    /**
     * 更新明细
     */
    @FieldExecuteAttr
    private String note;


    /**
     * 创建时间
     */
    @FieldExecuteAttr(1)
    private Date createTime;

    /**
     * 更新时间
     */
    @FieldExecuteAttr(1)
    private Date updateTime;
}