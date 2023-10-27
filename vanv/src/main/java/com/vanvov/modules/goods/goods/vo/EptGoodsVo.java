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
import com.vanvov.modules.common.annotation.*;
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

    /**
     * 商品名称
     */
    @GoodsXls(1)
    @ExcelProperty
    @I18n("poi.head.goods.name")
    @ColumnWidth(20)
    private String goodsName;

    @ExcelProperty
    @I18n("poi.head.goods.sku")
    @ColumnWidth(20)
    private String sku;
    /**
     * 条形码
     */
    @Pattern(regexp = "^\\d{0,32}", message = "goods.input.barcode.regex")
    @GoodsXls
    @GoodsPriceXls
    @ExcelProperty
    @I18n("poi.head.goods.barcode")
    @ColumnWidth(15)
    private String barCode;

    /**
     * 计价单位
     */
    @GoodsXls(2)
    @ExcelProperty
    @I18n("poi.head.goods.unit")
    @ColumnWidth(15)
    private String salesUnit;

    /**
     * 零售价
     */
    @GoodsXls(3)
    @GoodsPriceXls(1)
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.retailPrice")
    @ContentStyle(dataFormat = 2)
    @ColumnWidth(20)
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @GoodsXls(4)
    @GoodsPriceXls(2)
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.memberPrice")
    @ColumnWidth(20)
    @ContentStyle(dataFormat = 2)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @GoodsXls(5)
    @GoodsPriceXls(3)
    @Digits(integer = 6, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.salePrice")
    @ContentStyle(dataFormat = 2)
    @ColumnWidth(20)
    private BigDecimal salePrice;

    /**
     * 二维码URL
     */
    @GoodsXls(6)
    @ExcelProperty
    @I18n("poi.head.goods.qrcode")
    @ColumnWidth(40)
    private String qrcodeUrl;

    /**
     * 刷新次数
     */

    @ExcelProperty
    @I18n("poi.head.refreshTimes")
    private Long refreshTimes;
    /**
     * 商品图片(多张用分号隔开)
     */
    @ResourceURL
    @ExcelProperty
    @I18n("poi.head.goods.photo")
    @ColumnWidth(80)
    private String goodsPhoto;

    /**
     * 商品类别
     */
    @ExcelProperty
    @I18n("poi.head.goods.category")
    @ColumnWidth(15)
    private String category;

    /**
     * 部门
     */
    @ExcelProperty
    @I18n("poi.head.goods.department")
    @ColumnWidth(15)
    private String department;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    @ExcelProperty
    @I18n("poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    /**
     * 创建时间
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.create.time")
    @ColumnWidth(25)
    private Date createTime;

    @JsonIgnore
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.update.time")
    @ColumnWidth(25)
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