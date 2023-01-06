package com.vanvov.system.controller;

import cn.hutool.core.util.StrUtil;
import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.entity.SysDept;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysDeptService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 部门信息
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/dept")
public class SysDeptController extends BaseController {
    private final ISysDeptService deptService;

    /**
     * 获取部门列表
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list")
    public Object list(SysDept dept) {
        return deptService.selectDeptList(dept);
    }

    /**
     * 查询部门列表（排除节点）
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list/exclude/{deptId}")
    public Object excludeChild(@PathVariable(value = "deptId", required = false) Long deptId) {
        List<SysDept> depts = deptService.selectDeptList(new SysDept());
        depts.removeIf(d -> d.getDeptId().intValue() == deptId || ArrayUtils.contains(d.getAncestors().split( ","), deptId + ""));
        return depts;
    }

    /**
     * 根据部门编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:query')")
    @GetMapping(value = "/{deptId}")
    public Object getInfo(@PathVariable Long deptId) {
        return deptService.selectDeptById(deptId);
    }

    /**
     * 获取部门下拉树列表
     */
    @SuccessHandle
    @GetMapping("/treeselect")
    public Object treeselect(SysDept dept) {
        List<SysDept> depts = deptService.selectDeptList(dept);
        return deptService.buildDeptTreeSelect(depts);
    }

    /**
     * 加载对应角色部门列表树
     */
    @SuccessHandle
    @GetMapping(value = "/roleDeptTreeselect/{roleId}")
    public Object roleDeptTreeselect(@PathVariable("roleId") Long roleId) {
        List<SysDept> depts = deptService.selectDeptList(new SysDept());
        Map<String, Object> map = new HashMap<>();
        map.put("checkedKeys", deptService.selectDeptListByRoleId(roleId));
        map.put("depts", deptService.buildDeptTreeSelect(depts));
        return map;
    }

    /**
     * 新增部门
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysDept dept) {
        if (UserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept))) {
            throw new CustomException("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        dept.setCreateBy(SecurityUtils.getUsername());
        return deptService.insertDept(dept);
    }

    /**
     * 修改部门
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysDept dept) {
        if (UserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept))) {
            throw new CustomException("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        if (dept.getParentId().equals(dept.getDeptId())) {
            throw new CustomException("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        }
        if (StrUtil.equals(UserConstants.DEPT_DISABLE, dept.getStatus()) && deptService.selectNormalChildrenDeptById(dept.getDeptId()) > 0) {
            throw new CustomException("该部门包含未停用的子部门！");
        }
        dept.setUpdateBy(SecurityUtils.getUsername());
        return deptService.updateDept(dept);
    }

    /**
     * 删除部门
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    @DeleteMapping("/{deptId}")
    public Object remove(@PathVariable Long deptId) {
        if (deptService.hasChildByDeptId(deptId)) {
            throw new CustomException("存在下级部门,不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId)) {
            throw new CustomException("部门存在用户,不允许删除");
        }
        return deptService.deleteDeptById(deptId);
    }
}
