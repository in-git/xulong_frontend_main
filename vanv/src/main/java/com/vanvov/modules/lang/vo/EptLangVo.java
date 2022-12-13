package com.vanvov.modules.lang.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
        import java.util.Date;
    import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: lang视图对象
 */
@Data
@ApiModel("lang视图对象")
public class EptLangVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @ApiModelProperty("主键")
    private Long id;

                                    /** 模块名 */
                                                            @Excel(name = "模块名")
                    @ApiModelProperty("模块名")
        private String moduleName;
                                /** 翻译数据 */
                                                            @Excel(name = "翻译数据")
                    @ApiModelProperty("翻译数据")
        private String data;
                                    
}
