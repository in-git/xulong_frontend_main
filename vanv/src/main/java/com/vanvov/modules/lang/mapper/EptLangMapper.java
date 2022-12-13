package com.vanvov.modules.lang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.lang.bo.EptLangQuery;
import com.vanvov.modules.lang.domain.EptLang;
import com.vanvov.modules.lang.vo.EptLangVo;
import org.apache.ibatis.annotations.Param;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: langMapper接口
 */
public interface EptLangMapper extends BaseMapper<EptLang> {
    /**
     * lang 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    IPage<EptLangVo> listPage(IPage<EptLangVo> iPage, @Param("ew") EptLangQuery param);

}
