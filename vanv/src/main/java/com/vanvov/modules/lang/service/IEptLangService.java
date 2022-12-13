package com.vanvov.modules.lang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.lang.domain.EptLang;
import com.vanvov.modules.lang.vo.EptLangVo;
import com.vanvov.modules.lang.bo.EptLangQuery;


import java.util.Collection;
import java.util.List;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: langService接口
 */
public interface IEptLangService extends IService<EptLang> {
    /**
     * lang 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    IPage<EptLangVo> listPage(IPage<EptLangVo> iPage, EptLangQuery param);

}
