package com.vanvov.modules.common.controller;

import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    private final ISysUserService userService;

    private final IEptStoreService iEptStoreService;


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
        int sum = 0;
        for (EptStore t : iEptStoreService.lambdaQuery().select(EptStore::getId)/*.isNull(EptStore::getStoreNo)*/.list()) {
            List<SysUser> sysUserList = userService.lambdaQuery().select(SysUser::getUserId).eq(SysUser::getDeptId, t.getId()).list();
            if (sysUserList != null && !sysUserList.isEmpty()) {
                SysUser sysUser = sysUserList.get(0);
                // 设置门店编号
                String No = String.format("E%08d", sysUser.getUserId());
                if (iEptStoreService.lambdaUpdate().set(EptStore::getStoreNo, No).eq(EptStore::getId, t.getId()).update()) {
                    sum += 1;
                }
            }
        }
        return sum;
    }
}