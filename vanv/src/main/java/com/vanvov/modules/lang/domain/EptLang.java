package com.vanvov.modules.lang.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: lang对象 ept_lang
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_lang")
public class EptLang implements Serializable{

private static final long serialVersionUID=1L;


/** 主键 */
                    @TableId(value = "id")
    private Long id;

/** 模块名 */
                private String moduleName;

/** 翻译数据 */
                private String data;

/** 创建时间 */
        @TableField(fill = FieldFill.INSERT)
                private Date createTime;

/** $column.columnComment */
            @TableField(fill = FieldFill.INSERT_UPDATE)
            private Date updateTime;

}
