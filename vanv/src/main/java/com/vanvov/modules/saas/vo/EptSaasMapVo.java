package com.vanvov.modules.saas.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 平台注册信息视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("平台注册信息视图对象")
public class EptSaasMapVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商户UID
     */
    @ExcelIgnore
    @ApiModelProperty("商户UID")
    @Pattern(regexp = "^\\w{32}$", message = "uid incorrect format! (eg: 6619b5d676ab4b63aed48856d6a10878)!")
    private String uid;

    /**
     * 总商户UID
     */
    @ApiModelProperty("总商户UID")
    @FieldExecuteAttr
    @ExcelProperty("总商户UID")
    @Pattern(regexp = "^\\w{32}$", message = "parent uid incorrect format! (eg: 6619b5d676ab4b63aed48856d6a10878)!")
    private String parentUid;

    /**
     * 平台标识
     */
    @ApiModelProperty("平台标识")
    @FieldExecuteAttr(required = "平台标识不能为空")
    @ExcelProperty("平台标识")
    private String platform;

    /**
     * 自定义参数
     */
    @ApiModelProperty("自定义参数")
    @FieldExecuteAttr
    @ExcelProperty("自定义参数")
    private String extendParams;

    /**
     * 账号ID
     */
    @ApiModelProperty("账号ID")
    @FieldExecuteAttr
    @ExcelProperty(value = "账号ID", converter = CustomLongConverter.class)
    private Long userId;

    /**
     * 账号ID
     */
    @ApiModelProperty("下次通知时间")
    @FieldExecuteAttr
    @ExcelProperty(value = "下次通知时间")
    private Integer retryTm;

    /**
     * 激活回调
     */
    @ApiModelProperty("激活回调")
    @FieldExecuteAttr
    @ExcelProperty("激活回调")
    private String notice;

    /**
     * SID
     */
    @ApiModelProperty("SID")
    @FieldExecuteAttr
    @ExcelProperty("SID")
    private String sid;

    /**
     * 状态 (0已注册 1审核中 2已注销)
     */
    @ApiModelProperty("状态 (0已注册 1审核中 2已注销)")
    @FieldExecuteAttr(required = "状态 不能为空")
    @ExcelProperty("状态 (0已注册 1审核中 2已注销)")
    private String status;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String sign;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long timestamp;
}
