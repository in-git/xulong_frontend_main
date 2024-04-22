package com.vanvov.modules.common.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.template.service.IEptTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/10/13
 */

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/common/api")
public class RefController {
    private final IEptStationService iEptStationService;

    private final IEptPriceTagService iEptPriceTagService;

    private final IEptStoreService iEptStoreService;

    private final IEptTemplateService iEptTemplateService;


    /**
     * 门店设备转移
     *
     * @param from 转出门店
     * @param to   转入门店
     */
    @PreAuthorize("hasRole('admin')")
    @SuccessHandle
    @GetMapping("shift")
    public Object refObject(@NotNull(message = "sunlux.dept.from.empty") Long from, @NotNull(message = "sunlux.dept.to.empty") Long to) {
        Map<String, Integer> r = new HashMap<>();
        r.put("station", iEptStationService.refModify(from, to));
        r.put("tag", iEptPriceTagService.refModify(from, to));
        return r;
    }

    @Deprecated
    @PreAuthorize("hasRole('admin')")
    @SuccessHandle
    @GetMapping("reset")
    public Object resetStoreNo() {
        return iEptStoreService.resetNo();
    }

    @PreAuthorize("hasRole('admin')")
    @SuccessHandle
    @GetMapping("auto/oss")
    public Object autoOSS() {
        LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStore::getId);
        Set<Long> sets = iEptStoreService.list(wrapper).stream().map(EptStore::getId).collect(Collectors.toSet());
        sets.add(0L);

        int count = 0;
        for (Long set : sets) {
            count += iEptTemplateService.autoOSS(set);
        }

        return count;
    }
}