package com.vanvov.modules.store.service;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.vo.EptStoreTree;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.system.domain.SysUser;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author vanv
 * @version 1.0
 * @description 门店业务层接口
 * @date 2022-12-27
 */
public interface IEptStoreService extends ICommonService<EptStore, EptStoreVo> {
    /**
     * 创建门店与门店账号
     *
     * @param vo   门店与账号
     * @param auto 设置总店
     */
    EptStoreVo createStoreAccount(EptStoreVo vo, boolean auto);

    /**
     * 更新门店与账号
     *
     * @param vo 门店与账号
     */
    EptStoreVo updateStoreAccount(EptStoreVo vo);

    /**
     * 销毁门店与相关门店账号
     *
     * @param ids 门店与账号
     */
    void destroyStoreAccount(List<Long> ids);

    /**
     * 重置门店管理员
     *
     * @param deptId   门店ID
     * @param username 账号
     * @param password 密码
     */
    SysUser resetStoreAccount(Long deptId, String username, String password);

    /**
     * 门店树形
     */
    List<EptStoreTree> tree();

    /**
     * 重置门店编码
     */
    int resetNo();

    /**
     * 所有上级门店
     */
    Map<String, Long> parents(@NotNull LoginUser user);
}