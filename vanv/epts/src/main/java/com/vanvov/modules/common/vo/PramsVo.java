package com.vanvov.modules.common.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/23
 */
@Getter
@Setter
public class PramsVo {
    /**
     * 分页大小
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Integer pageSize;

    /**
     * 当前页数
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Integer pageNum;

    /**
     * 排序列
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String orderByColumn;

    /**
     * 排序的方向desc或者asc
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String isAsc;
    /**
     * 关键词
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String keyword;
    /**
     * 查询数据范围
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scope;
    /**
     * 查询参数模式
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String queryType;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String history;

    /**
     * 门店ID
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long filterId;

    /**
     * 请求参数
     */
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Map<String, Object> params = new HashMap<>();

    public Integer getPageSize() {
        return pageSize == null ? 10 : pageSize;
    }

    public Integer getPageNum() {
        return pageNum == null ? 1 : pageNum;
    }

    public Map<String, Object> getParams() {
        params.put("scope", scope == null ? "0" : (filterId == null ? scope : "0"));
        params.put("queryType", queryType);
        params.put("history", "0".equals(history));
        return params;
    }
}