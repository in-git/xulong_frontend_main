package com.vanvov.modules.library.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;

/**
 * @author vanv
 * @version 1.0
 * @description 素材库业务层接口
 * @date 2024-03-01
 */
public interface IEptResourceLibraryService extends ICommonService<EptResourceLibrary, EptResourceLibraryVo> {

    /**
     * 驳回素材
     *
     * @param library 素材
     */
    boolean reject(EptResourceLibraryVo library);

    /**
     * 通过素材
     *
     * @param ids 素材
     */
    boolean through(Long[] ids);


    /**
     * @param deptId   门店ID
     * @param parentId 父级门店ID
     */
    int sync(Long deptId, Long parentId);
}
