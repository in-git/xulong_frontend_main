package com.vanvov.modules.goods.goods.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import io.swagger.annotations.ApiModel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.Digits;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @author vanv
 * @version 1.0
 * @description 商品视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel("商品视图对象")
public class EptGoodsVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品Id
     */
    @ExcelIgnore
    private Long goodsId;

    @ExcelProperty("商品SKU")
    private String sku;

    /**
     * 商品名称
     */
    @ExcelProperty("商品名称")
    private String goodsName;

    /**
     * 条形码
     */
    @Pattern(regexp = "^\\d{0,32}", message = "goods.input.barcode.regex")
    @ExcelProperty("条形码")
    private String barCode;

    /**
     * 计价单位
     */
    @ExcelProperty("计价单位")
    private String salesUnit;

    /**
     * 零售价
     */
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty("零售价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty("会员价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty("促销价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal salePrice;

    /**
     * 二维码URL
     */
    @ExcelProperty("二维码")
    @ColumnWidth(25)
    private String qrcodeUrl;

    /**
     * 刷新次数
     */

    @ExcelProperty("刷新次数")
    private Long refreshTimes;
    /**
     * 商品图片(多张用分号隔开)
     */
    @ResourceURL
    @ExcelProperty("商品图片")
    @ColumnWidth(40)
    private String goodsPhoto;

    /**
     * 商品类别
     */
    @ExcelProperty("商品类别")
    @ColumnWidth(40)
    private String category;

    /**
     * 部门
     */
    @ExcelProperty("部门")
    @ColumnWidth(40)
    private String department;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    /**
     * 创建时间
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "创建时间", converter = CustomDateConverter.class)
    private Date createTime;

    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "更新时间", converter = CustomDateConverter.class)
    @JsonIgnore
    private Date updateTime;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long lastUpdate;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Map<String, Object>> tagCount;

    /**
     * 最近操作时间
     */
    public Long getLastUpdate() {
        return null == updateTime ? (null == createTime ? 0L : createTime.getTime()) : updateTime.getTime();
    }

    @ExcelIgnore
    private List<EptGoodsExpandVo> expands;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String extendParams;
}