package com.vanvov.modules.library.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.EasyRewrite;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 素材库视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("素材库视图对象")
public class EptResourceLibraryVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    private Long resId;

    /**
     * 名称
     */
    @FieldExecuteAttr(required = "名称不能为空")
    @ExcelProperty("名称")
    private String name;

    /**
     * 类型（0图片 1视频 2字体 3文档 4归档 5其他）
     */
    @FieldExecuteAttr(required = "类型不能为空")
    @ExcelProperty("类型（0图片 1视频 2字体 3文档 4归档 5其他）")
    private String type;

    /**
     * 语种支持（eg:zh、en...）
     */
    @FieldExecuteAttr(required = "语种支持不能为空")
    @ExcelProperty("语种支持（eg:zh、en...）")
    private String lang;

    /**
     * 索引标签
     */
    @FieldExecuteAttr
    @ExcelProperty("索引标签")
    private String word;

    /**
     * URL
     */
    @FieldExecuteAttr(required = "URL不能为空")
    @ExcelProperty("URL")
    private String uri;

    /**
     * 封面
     */
    @FieldExecuteAttr(required = "封面不能为空")
    @ExcelProperty("封面")
    private String cover;

    /**
     * MD5
     */
    @FieldExecuteAttr/*(required = "MD5不能为空")*/
    @ExcelProperty("MD5")
    private String md5;

    /**
     * 格式
     */
    @FieldExecuteAttr
    @ExcelProperty("格式")
    private String format;

    /**
     * 字节大小
     */
    @FieldExecuteAttr/*(required = "字节大小不能为空")*/
    @ExcelProperty(value = "字节大小", converter = CustomLongConverter.class)
    private Long bytes;

    /**
     * 类型（0私有 1共享）
     */
    @ExcelIgnore
    @I18n("poi.head.goods.share")
    @EasyRewrite(value = "share")
    private String share;

    /**
     * 云存储(0是 1否)
     */
    @FieldExecuteAttr/*(required = "云存储不能为空")*/
    @ExcelProperty("云存储(0是 1否)")
    private String oss;

    /**
     * 状态（0生效 1审核中 2驳回）
     */
    @FieldExecuteAttr(1)
    @ExcelProperty("状态（0生效 1审核中 2驳回）")
    private String status;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

    /**
     * 素材尺寸（eg:296*128）
     */
    @FieldExecuteAttr(required = "素材尺寸不能为空")
    @ExcelProperty("素材尺寸（eg:296*128）")
    private Long sizeId;

    /**
     * 原因
     */
    @FieldExecuteAttr
    private String reason;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新者
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @ExcelProperty
    @I18n(value = "poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;
}