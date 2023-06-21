package com.vanvov.modules.fonts.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.fonts.domain.EptFonts;
import com.vanvov.modules.fonts.service.IEptFontsService;
import com.vanvov.modules.fonts.vo.EptFontsVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;

/**
 * @author vanv
 * @version 1.0
 * @description 字体控制器
 * @date 2023-05-23
 */

@Api(value = "字体控制器", tags = {"字体管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/fonts/fonts")
public class EptFontsController {
    private final IEptFontsService iEptFontsService;

    /**
     * 查询字体
     */
    @ApiOperation("查询字体")
    @PreAuthorize("@ss.hasPermi('fonts:fonts:list')")
    @GetMapping("/list")
    public Object list(EptFontsVo param) {
        return iEptFontsService.mListPage(param);
    }

    /**
     * 获取字体详细信息
     */
    @ApiOperation("获取字体详细信息")
    @PreAuthorize("@ss.hasPermi('fonts:fonts:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("id") Long id) {
        EptFonts obj = iEptFontsService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        return obj;
    }

    /**
     * 新增字体
     */
    @ResourceURL
    @ApiOperation("新增字体")
    @PreAuthorize("@ss.hasPermi('fonts:fonts:add')")
    @PostMapping
    public Object add(@RequestBody EptFontsVo vo) {
        if (!iEptFontsService.addVo(vo, EptFonts.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改字体
     */
    @ResourceURL
    @ApiOperation("修改字体")
    @PreAuthorize("@ss.hasPermi('fonts:fonts:edit')")
    @PutMapping
    public Object edit(@RequestBody EptFontsVo vo) {
        if (!iEptFontsService.editVo(vo, EptFonts.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除字体
     */
    @ApiOperation("删除字体")
    @PreAuthorize("@ss.hasPermi('fonts:fonts:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) {
        if (!iEptFontsService.removeByIds(Arrays.asList(ids))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
