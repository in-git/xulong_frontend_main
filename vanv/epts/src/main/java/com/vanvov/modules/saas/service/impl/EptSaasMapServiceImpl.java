package com.vanvov.modules.saas.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.http.HttpUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.mapper.EptSaasMapMapper;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 平台注册信息业务层处理
 * @date 2023-04-06
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptSaasMapServiceImpl extends ServiceImpl<EptSaasMapMapper, EptSaasMap> implements IEptSaasMapService {
    private final IEptSaasService saasService;
    private final IEptStoreService storeService;
    private final IEptGoodsFieldService goodsFieldService;
    private final ScheduledExecutorService executorService;

    /**
     * 平台注册信息 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptSaasMapVo> mListPage(EptSaasMapVo vo) {
        IPage<EptSaasMapVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSaasMapVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSaasMapVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptSaasMapVo> mList(EptSaasMapVo vo) {
        if (vo == null) new EptSaasMapVo();
        List<EptSaasMapVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * @param param 用户数据
     */
    @Override
    public String active(EptSaasMapVo param) {
        if (lambdaQuery().select(EptSaasMap::getUid).eq(EptSaasMap::getStatus, "1").eq(EptSaasMap::getUid, param.getUid()).count() == 0) {
            throw new CustomI18nException("saas.uid.active.list.not", param.getUid());
        }
        String platform = StringUtils.isBlank(param.getPlatform()) ? "NOT" : param.getPlatform();

        EptStoreVo vo = new EptStoreVo();
        // 平台标识+截取前5位作为门店名称
        vo.setStoreName(platform + "_" + param.getUid().substring(0, 5));
        vo.setStoreManager(platform);
        vo.setUsername(param.getUid());
        vo.setPassword(param.getUid());
        EptStoreVo storeVo = storeService.createStoreAccount(vo, true);
        Long id = storeVo.getId();
        if (!lambdaUpdate().set(EptSaasMap::getDeptId, id).set(EptSaasMap::getStatus, "0").eq(EptSaasMap::getUid, param.getUid()).update()) {
            storeService.destroyStoreAccount(List.of(id));
            throw new CustomI18nException("saas.uid.active.failed", param.getUid());
        }
        // 扩展属性
        if (StringUtils.isNotBlank(param.getExtendParams())) {
            List<EptGoodsField> list = JSON.parseObject(param.getExtendParams()).entrySet().stream().filter(t -> StringUtils.isNotBlank(t.getKey())).filter(t -> StringUtils.isNotBlank((String) t.getValue())).map(t -> {
                EptGoodsField field = new EptGoodsField();
                field.setDeptId(storeVo.getId());
                field.setFieldCode(t.getKey());
                field.setFieldName((String) t.getValue());
                return field;
            }).collect(Collectors.toList());
            // 添加扩展字段
            goodsFieldService.saveBatch(list);
        }
        // 异步执行通知
        executorService.schedule(() -> {
            EptSaasMap map = lambdaQuery().select(EptSaasMap::getUid, EptSaasMap::getNotice, EptSaasMap::getSid, EptSaasMap::getRetryTm).eq(EptSaasMap::getUid, param.getUid()).one();
            try {
                notice(map);
            } catch (NoSuchAlgorithmException e) {
                log.error("NOTICE", e);
            }
        }, 500, TimeUnit.MILLISECONDS);
        return "SUCCESS";
    }

    /**
     * @param map 商户
     */
    @Override
    public void notice(EptSaasMap map) throws NoSuchAlgorithmException {
        if (map == null) return;

        if (StrUtils.isURL(map.getNotice())) {
            Integer retryTm = map.getRetryTm();
            // 判断是否超过次数 15 30 60 120
            if (retryTm > 120) {
                lambdaUpdate().set(EptSaasMap::getRetryTm, 0).eq(EptSaasMap::getUid, map.getUid()).update();
                return;
            }
            String encrypt = saasService.lambdaQuery().select(EptSaas::getEncrypt).eq(EptSaas::getSid, map.getSid()).oneOpt().map(EptSaas::getEncrypt).orElse(null);
            if (encrypt == null) return;

            long timestamp = System.currentTimeMillis();
            String sign = StrUtils.sign(map.getSid(), encrypt, map.getSid(), timestamp);

            String params = "uid=" + map.getUid() + "&sign=" + sign + "&timestamp=" + timestamp;
            String str = HttpUtils.get(map.getNotice(), params);

            if (str.isEmpty() || 200 != JSON.parseObject(str).getInteger("status")) {
                lambdaUpdate().set(EptSaasMap::getRetryTm, retryTm == -1 ? 15 : retryTm * 2).set(EptSaasMap::getUpdateTime, LocalDateTime.now()).eq(EptSaasMap::getUid, map.getUid()).update();
            } else {
                lambdaUpdate().set(EptSaasMap::getRetryTm, -1).eq(EptSaasMap::getUid, map.getUid()).update();
            }
        }
    }

    /**
     * 通知重推
     */
    @Override
    public void noticeRetry() {
        List<EptSaasMap> list = lambdaQuery().select(EptSaasMap::getUid, EptSaasMap::getNotice, EptSaasMap::getSid, EptSaasMap::getRetryTm, EptSaasMap::getUpdateTime).eq(EptSaasMap::getStatus, "1").ne(EptSaasMap::getRetryTm, -1).ne(EptSaasMap::getRetryTm, 0).list();
        if (list.isEmpty()) return;

        final long currentTime = System.currentTimeMillis();
        // 过滤需要推送的数据
        list = list.stream().filter(t -> {
            long tm = t.getRetryTm() * 60 * 1000 + t.getUpdateTime().getTime();
            return currentTime >= tm;
        }).collect(Collectors.toList());
        try {
            for (EptSaasMap map : list) {
                notice(map);
            }
        } catch (NoSuchAlgorithmException e) {
            log.error("NOTICE_RETRY", e);
        }
    }
}
