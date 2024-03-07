package com.vanvov.modules.fonts.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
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
import java.awt.*;
import java.io.IOException;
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
    @ResourceURL
    @ApiOperation("查询字体")
    //@PreAuthorize("hasAuthority('fonts:fonts:list')")
    @GetMapping("/list")
    public Object list(EptFontsVo param) {
        return iEptFontsService.mListPage(param);
    }

    /**
     * 新增字体
     */
    @GenParamValue
    @ResourceURL
    @ApiOperation("新增字体")
    @PreAuthorize("hasAuthority('fonts:fonts:add')")
    @PostMapping
    public Object add(@RequestBody EptFontsVo vo) throws IOException, FontFormatException {
        if (!iEptFontsService.addVo(vo, EptFonts.class)) {
            throw new CustomI18nException();
        }
        ImageUtils.resetFonts(new String[]{vo.getPath()}, false);
        return vo;
    }

    /**
     * 修改字体
     */
    @ResourceURL
    @ApiOperation("修改字体")
    @PreAuthorize("hasAuthority('fonts:fonts:edit')")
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
    @PreAuthorize("hasAuthority('fonts:fonts:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) throws IOException, FontFormatException {
        String[] strings = iEptFontsService.lambdaQuery().select(EptFonts::getPath).in(EptFonts::getId, Arrays.asList(ids)).list()
                .stream().map(EptFonts::getPath).toArray(String[]::new);
        if (!iEptFontsService.removeByIds(Arrays.asList(ids))) {
            throw new CustomI18nException();
        }
        ImageUtils.resetFonts(strings, true);
        return "SUCCESS";
    }
}
