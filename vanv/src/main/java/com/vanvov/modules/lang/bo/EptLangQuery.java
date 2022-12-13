package com.vanvov.modules.lang.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * lang分页查询对象 ept_lang
 *
 * @author vanvov
 * @date 2022-12-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("lang分页查询对象")
public class EptLangQuery extends BaseEntity {

                                    /** 模块名 */
                    @ApiModelProperty("模块名")
        private String moduleName;
                                /** 翻译数据 */
                    @ApiModelProperty("翻译数据")
        private String data;
                                    
}