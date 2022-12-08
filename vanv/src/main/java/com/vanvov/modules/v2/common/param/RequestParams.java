package com.vanvov.modules.v2.common.param;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:07
 * @description: 查询条件
 */

@Getter
@Setter
@ToString
public class RequestParams {
    /**
     * 页码
     */
    private int pageNum;
    /**
     * 页数
     */
    private int pageSize;
    /**
     * 排序方式
     */
    private String isAsc;
    /**
     * 排序字段
     */
    private String orderByColumn;

}
