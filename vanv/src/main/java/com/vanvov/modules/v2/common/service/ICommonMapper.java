package com.vanvov.modules.v2.common.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/28
 */
public interface ICommonMapper<T, V> extends BaseMapper<T> {
    /**
     * @param page 分页信息
     * @param vo   查询条件
     */
    IPage<V> mListPage(IPage<V> page, @Param("ew") V vo);

    /**
     * @param vo 查询条件
     */
    List<V> mListPage(@Param("ew") V vo);
}
