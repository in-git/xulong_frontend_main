package com.vanvov.modules.saas.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.mapper.EptSaasMapper;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasVo;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description saas平台信息业务层处理
 * @date 2023-04-06
 */
@Service
public class EptSaasServiceImpl extends ServiceImpl<EptSaasMapper, EptSaas> implements IEptSaasService {
    /**
     * saas平台信息 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptSaasVo> mListPage(EptSaasVo vo) {
        IPage<EptSaasVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSaasVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSaasVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptSaasVo> mList(EptSaasVo vo) {
        if (vo == null) new EptSaasVo();
        List<EptSaasVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public EptSaasVo createSaas(EptSaasVo saas) {
        String platform = saas.getPlatform();

        LambdaQueryWrapper<EptSaas> wrapper = new LambdaQueryWrapper<EptSaas>().eq(EptSaas::getPlatform, saas.getPlatform());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("saas.platform.exists", platform);
        }

        String sid = RandomStringUtils.random(32, true, true).toLowerCase();
        saas.setSid(sid);
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update((platform + sid).getBytes(StandardCharsets.UTF_8));
            String encrypt = new BigInteger(1, md.digest()).toString(16);
            saas.setEncrypt(encrypt);
        } catch (NoSuchAlgorithmException e) {
            throw new CustomI18nException(e);
        }

        if (this.addVo(saas, EptSaas.class)) {
            return saas;
        }
        throw new CustomI18nException();
    }
}
