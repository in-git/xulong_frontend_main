package com.vanvov.modules.template.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.EptTemplateVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 模版Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptTemplateMapper extends BaseMapper<EptTemplate> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptTemplateVo> mListPage(IPage<EptTemplateVo> page, @Param("ew") EptTemplateVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptTemplateVo> mListPage(@Param("ew") EptTemplateVo vo);
}
