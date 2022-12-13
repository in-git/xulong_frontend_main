package com.vanvov.modules.lang.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.lang.bo.EptLangQuery;
import com.vanvov.modules.lang.domain.EptLang;
import com.vanvov.modules.lang.mapper.EptLangMapper;
import com.vanvov.modules.lang.vo.EptLangVo;
import com.vanvov.modules.lang.service.IEptLangService;
import org.springframework.stereotype.Service;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: langService业务层处理
 */
@Service
public class EptLangServiceImpl extends ServiceImpl<EptLangMapper, EptLang> implements IEptLangService {
    /**
     * lang 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    @Override
    public IPage<EptLangVo> listPage(IPage<EptLangVo> iPage, EptLangQuery param) {
        return this.baseMapper.listPage(iPage, param);
    }
}
