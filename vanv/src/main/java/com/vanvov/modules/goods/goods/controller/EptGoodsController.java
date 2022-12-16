package com.vanvov.modules.goods.goods.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.bo.EptGoodsAddBo;
import com.vanvov.modules.goods.goods.bo.EptGoodsEditBo;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品信息Controller
 *
 * @author vanv
 * @date 2021-10-09
 */

@Slf4j
@Api(value = "商品信息控制器", tags = {"商品信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/goods")
public class EptGoodsController extends BaseController {

    private final IEptGoodsService iEptGoodsService;
    private final IEptGoodsExpandService iEptGoodsExpandService;
    private final TokenService tokenService;
    private final IEptGoodsFieldService iEptGoodsFieldService;

    /**
     * 查询商品信息列表
     */
    @ApiOperation("查询商品信息列表")
    @PreAuthorize("@ss.hasPermi('goods:goods:list')")
    @GetMapping("/list")
    public TableDataInfo<EptGoodsVo> list(@Validated EptGoodsQueryBo bo) {
        return iEptGoodsService.queryPageList(bo);
    }

    @ApiOperation("查询所有商品信息列表")
    @PreAuthorize("@ss.hasPermi('goods:goods:list')")
    @GetMapping("/findGoods")
    public AjaxResult<List<EptGoodsVo>> findGoods() {
        return AjaxResult.success(iEptGoodsService.findGoods());
    }

    /**
     * 导出商品信息列表
     *
     * @return
     */
    @ApiOperation("导出商品信息列表")
    @PreAuthorize("@ss.hasPermi('goods:goods:export')")
    @Log(title = "商品信息", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(@Validated EptGoodsQueryBo bo) {
        List<EptGoodsVo> list = iEptGoodsService.queryList(bo);
        ExcelUtil<EptGoodsVo> util = new ExcelUtil<EptGoodsVo>(EptGoodsVo.class);
        return util.exportExcel(list, "商品信息");
    }

    /**
     * 获取商品信息详细信息
     */
    @ApiOperation("获取商品信息详细信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:query')")
    @GetMapping("/{goodsId}")
    public AjaxResult<EptGoodsVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("goodsId") Long goodsId) {
        EptGoods info = iEptGoodsService.getById(goodsId);
        List<EptGoodsExpandVo> expands = iEptGoodsExpandService.findExpandGoodsId(info.getGoodsId(), true);
        EptGoodsVo goodsVo = BeanUtil.toBean(info, EptGoodsVo.class);
        goodsVo.setExpands(expands);
        return AjaxResult.success(goodsVo);
    }

    /**
     * 新增商品信息
     */
    @ApiOperation("新增商品信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:add')")
    @Log(title = "商品信息", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptGoodsAddBo bo) {
        EptGoods add = BeanUtil.toBean(bo, EptGoods.class);
        boolean bool = iEptGoodsService.save(add);
        saveExpand(bo.getExpands(), add.getGoodsId());
        return toAjax(bool);
    }

    /**
     * 修改商品信息
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("修改商品信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @Log(title = "商品信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult<Void> edit(@Validated @RequestBody EptGoodsEditBo bo) {

        EptGoods update = BeanUtil.toBean(bo, EptGoods.class);

        boolean bool = iEptGoodsService.updateById(update);

        saveExpand(bo.getExpands(), update.getGoodsId());
        // todo 待迁移
        SpringUtils.getBean(SendService.class).goodsUpdate(update);

        return toAjax(bool);
    }

    private void saveExpand(List<EptGoodsExpandVo> expandVos, Long goodsId) {
        //删除
        LambdaQueryWrapper<EptGoodsExpand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoodsExpand::getGoodsId, goodsId);
        iEptGoodsExpandService.remove(wrapper);

        if (CollUtil.isNotEmpty(expandVos)) {
            List<EptGoodsExpand> expandUpdates = new ArrayList<>();
            for (EptGoodsExpandVo expandVo : expandVos) {
                EptGoodsExpand expandUpdate = BeanUtil.toBean(expandVo, EptGoodsExpand.class);
                expandUpdate.setGoodsId(goodsId);
                expandUpdates.add(expandUpdate);
            }
            iEptGoodsExpandService.saveBatch(expandUpdates);
        }
    }

    /**
     * 删除商品信息
     */
    @ApiOperation("删除商品信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:remove')")
    @Log(title = "商品信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{goodsIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] goodsIds) {
        return toAjax(iEptGoodsService.removeByIds(Arrays.asList(goodsIds)));
    }

    /**
     * @return
     * @author mds
     * @DateTime 2021年10月12日 上午9:52:37
     * @serverComment 获取商品扩展字段信息
     */
    @ApiOperation("获取商品扩展字段信息")
    @GetMapping("/findGoodsExpandFields")
    public AjaxResult<List<EptGoodsExpandVo>> findGoodsExpandFields() {
        List<EptGoodsField> fields = iEptGoodsFieldService.findGoodsExpandFields();
        List<EptGoodsExpandVo> fieldVos = new ArrayList<>();
        for (EptGoodsField field : fields) {
            fieldVos.add(BeanUtil.toBean(field, EptGoodsExpandVo.class));
        }
        return AjaxResult.success(fieldVos);
    }

    /**
     * @return
     * @author mds
     * @DateTime 2021年10月12日 上午10:04:24
     * @serverComment 商品导入模板下载
     */
    @ApiOperation("商品导入模板下载")
    @PreAuthorize("@ss.hasPermi('goods:goods:import')")
    @Log(title = "商品导入模板下载", businessType = BusinessType.OTHER)
    @GetMapping("/downImportTemplate")
    public AjaxResult downImportTemplate() {
        // 获取商品字段
        List<EptGoodsField> fields = iEptGoodsFieldService.findGoodsExpandFields();
        // 过滤出正在使用的字段
        List<String> list = fields.stream().filter(t -> "0".equals(t.getStatus())).map(EptGoodsField::getFieldName).collect(Collectors.toList());
        // 传入拓展字段
        ExcelUtil<EptGoodsImportTemplateVo> util = new ExcelUtil<>(EptGoodsImportTemplateVo.class);
        return AjaxResult.success(util.exportTemplate("商品导入", list));
    }

    /**
     * @return
     * @author mds
     * @DateTime 2021年10月12日 上午10:04:24
     * @serverComment 商品改价模板下载
     */
    @ApiOperation("商品改价模板下载")
    @PreAuthorize("@ss.hasPermi('goods:goods:batchChangePrice')")
    @Log(title = "商品改价模板下载", businessType = BusinessType.OTHER)
    @GetMapping("/downPriceTemplate")
    public AjaxResult downPriceTemplate() {
        ExcelUtil<EptGoodsPriceTemplateVo> util = new ExcelUtil<EptGoodsPriceTemplateVo>(EptGoodsPriceTemplateVo.class);
        return AjaxResult.success(util.exportTemplate("商品改价"));
    }

    /**
     * @param file
     * @param updateSupport
     * @param type          导入数据类型 import:导入商品信息 price:批量改价
     * @return
     * @throws Exception
     * @author mds
     * @DateTime 2021年10月12日 上午11:33:32
     * @serverComment 商品数据导入、批量改价
     */
    @ApiOperation("商品数据导入、批量改价")
    @SuccessHandle(value = 1)
    @Log(title = "商品管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasAnyPermi('goods:goods:import, goods:goods:batchChangePrice')")
    @PostMapping("/importGoods")
    public Object importGoods(MultipartFile file, int updateSupport, @RequestParam("utype") String type) throws Exception {

        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String username = loginUser.getUsername();
        if (StrUtil.equals("import", type)) {
            ExcelUtil<EptGoodsImportTemplateVo> util = new ExcelUtil<>(EptGoodsImportTemplateVo.class);
            List<EptGoodsImportTemplateVo> goodsList = util.importExcel(file.getInputStream());
            return iEptGoodsService.importGoods(goodsList, updateSupport == 0, username);
        }
        if (StrUtil.equals("price", type)) {
            ExcelUtil<EptGoodsPriceTemplateVo> util = new ExcelUtil<>(EptGoodsPriceTemplateVo.class);
            List<EptGoodsPriceTemplateVo> goodsList = util.importExcel(file.getInputStream());
            return iEptGoodsService.batchChangePrice(goodsList, updateSupport == 0, username);
        }

        return "未执行任何操作";
    }

    /**
     * 验证条形码唯一
     */
    @ApiOperation("验证条形码唯一")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @Log(title = "商品条形码", businessType = BusinessType.OTHER)
    @GetMapping("/verifyBarCode")
    public AjaxResult<Boolean> verifyBarCode(@Validated EptGoodsEditBo bo) {
        return AjaxResult.success(iEptGoodsService.verifyBarCode(bo.getGoodsId(), bo.getBarCode()));
    }

    /**
     * 根据商品条形码获取商品信息详细信息
     */
    @ApiOperation("（根据商品条形码）获取商品信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:query')")
    @GetMapping("/findGoodsByBarcode")
    public AjaxResult<EptGoodsVo> findGoodsByBarcode(@NotNull(message = "不能忽略指定条形码") String barCode) {
        EptGoodsVo goodsVo = iEptGoodsService.findGoodsByBarcode(barCode);
        List<EptGoodsExpandVo> expands = iEptGoodsExpandService.findExpandGoodsId(goodsVo.getGoodsId(), true);
        goodsVo.setExpands(expands);

        return AjaxResult.success(goodsVo);
    }
}
