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
import javax.validation.constraints.NotBlank;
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
    @NotBlank(message = "goods.input.name.empty")
    @Manifest
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.name")
    @ColumnWidth(20)
    private String goodsName;

    /**
     * 商品SKU
     */
    @Manifest(2)
    @FixedFields
    @GoodsPriceXls(1)
    @ExcelProperty
    @I18n("poi.head.goods.sku")
    @ColumnWidth(20)
    private String sku;

    /**
     * 条形码
     */
    @Pattern(regexp = "^[\\x00-\\xff]{1,120}", message = "goods.input.barcode.regex")
    @Manifest(1)
    @FixedFields
    @GoodsPriceXls
    @ExcelProperty
    @I18n("poi.head.goods.barcode")
    @ColumnWidth(15)
    private String barCode;

    /**
     * 计价单位
     */
    @Manifest(3)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.unit")
    @ColumnWidth(15)
    private String salesUnit;

    /**
     * 零售价
     */
    @Manifest(4)
    @FixedFields
    @GoodsPriceXls(2)
    @Digits(integer = 10, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.retailPrice")
    @ContentStyle(dataFormat = 2)
    @ColumnWidth(20)
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @Manifest(5)
    @FixedFields
    @GoodsPriceXls(3)
    @Digits(integer = 10, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.memberPrice")
    @ColumnWidth(20)
    @ContentStyle(dataFormat = 2)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @Manifest(6)
    @FixedFields
    @GoodsPriceXls(4)
    @Digits(integer = 10, fraction = 2, message = "goods.input.price")
    @ExcelProperty
    @I18n("poi.head.goods.salePrice")
    @ContentStyle(dataFormat = 2)
    @ColumnWidth(20)
    private BigDecimal salePrice;

    /**
     * 规格
     */
    @Manifest(7)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.specif")
    @ColumnWidth(15)
    private String specif;

    /**
     * 等级
     */
    @Manifest(8)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.grade")
    @ColumnWidth(15)
    private String grade;

    /**
     * 产地
     */
    @Manifest(9)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.origin")
    @ColumnWidth(20)
    private String origin;

    /**
     * 库存
     */
    @Manifest(10)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.stock")
    @ColumnWidth(15)
    private Integer stock;

    /**
     * 型号
     */
    @Manifest(11)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.model")
    @ColumnWidth(20)
    private String model;

    /**
     * 货号
     */
    @Manifest(12)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.itemNo")
    @ColumnWidth(20)
    private String itemNo;

    /**
     * 促销开始
     */
    @Manifest(13)
    @FixedFields
    @I18n("poi.head.goods.promotionBegin")
    @ColumnWidth(25)
    private String promotionBegin;

    /**
     * 促销结束
     */
    @Manifest(14)
    @FixedFields
    @I18n("poi.head.goods.promotionEnd")
    @ColumnWidth(25)
    private String promotionEnd;

    /**
     * 生产日期
     */
    @Manifest(15)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.promotionDate")
    @ColumnWidth(25)
    private String productionDate;

    /**
     * 仓库
     */
    @Manifest(16)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.warehouse")
    @ColumnWidth(25)
    private String warehouse;

    /**
     * 仓位
     */
    @Manifest(17)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.freightSpace")
    private String freightSpace;

    /**
     * 保质期
     */
    @Manifest(18)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.shelfLife")
    private String shelfLife;

    /**
     * 模式
     */
    @Manifest(19)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.mode")
    private String mode;

    /**
     * 二维码URL
     */
    @Manifest(20)
    @FixedFields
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
     * 商品图片
     */

    @Manifest(21)
    @ResourceURL
    @ExcelProperty
    @I18n("poi.head.goods.photo")
    @ColumnWidth(80)
    private String goodsPhoto;

    /**
     * 商品视频
     */
    @Manifest(24)
    @ResourceURL
    @ExcelProperty
    @I18n("poi.head.goods.video")
    @ColumnWidth(80)
    private String goodsVideo;

    /**
     * 封面
     */
    @ExcelIgnore
    private String cover;

    /**
     * 商品类别
     */
    @Manifest(22)
    @FixedFields
    @ExcelProperty
    @I18n("poi.head.goods.category")
    @ColumnWidth(15)
    private String category;

    /**
     * 部门
     */
    @Manifest(23)
    @ExcelProperty
    @I18n("poi.head.goods.department")
    @ColumnWidth(15)
    private String department;

    /**
     * 类型（0私有 1共享）
     */
    @ExcelIgnore
    @I18n("poi.head.goods.share")
    @EasyRewrite(value = "share")
    private String share;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    @Manifest(22)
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

    /**
     * 禁止编辑
     */
    @Disable
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean disable;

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