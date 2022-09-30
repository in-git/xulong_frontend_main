package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.Validator;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.file.ImageBackendingUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.bo.EptPriceTagAddBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 价签管理Controller
 *
 * @author vanv
 * @date 2021-10-12
 */
@Api(value = "价签管理控制器", tags = {"价签管理管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/priceTag/priceTag")
public class EptPriceTagController extends BaseController {

    private final IEptPriceTagService iEptPriceTagService;
    private final TokenService tokenService;
    private final IEptGoodsService iEptGoodsService;
    private final IEptTemplateService iEptTemplateService;

    /**
     * 查询价签管理列表
     */
    @ApiOperation("查询价签管理列表")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:list')")
    @GetMapping("/list")
    public TableDataInfo<EptPriceTagVo> list(@Validated EptPriceTagQueryBo bo) {
        return iEptPriceTagService.queryPageList(bo);
    }

    /**
     * 导出价签管理列表
     */
    @ApiOperation("导出价签管理列表")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:export')")
    @Log(title = "价签管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptPriceTagVo> export(@Validated EptPriceTagQueryBo bo) {
        List<EptPriceTagVo> list = iEptPriceTagService.queryList(bo);
        ExcelUtil<EptPriceTagVo> util = new ExcelUtil<EptPriceTagVo>(EptPriceTagVo.class);
        return util.exportExcel(list, "价签管理");
    }

    /**
     * 获取价签管理详细信息
     */
    @ApiOperation("获取价签管理详细信息")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/{tagId}")
    public AjaxResult<EptPriceTagVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("tagId") Long tagId) {
        EptPriceTag info = iEptPriceTagService.getById(tagId);
        EptPriceTagVo vo =  BeanUtil.toBean(info, EptPriceTagVo.class);
        if(Validator.isNotNull(info) && Validator.isNotNull(info.getGoodsId()) ){
            EptGoods goods = iEptGoodsService.getById(info.getGoodsId());
            if(Validator.isNotNull(goods)){
                vo.setGoodsName(goods.getGoodsName());
            }
        }
        return AjaxResult.success(vo);
    }

    /**
     * 新增价签管理
     */
    @ApiOperation("新增价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:add')")
    @Log(title = "价签管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptPriceTagAddBo bo) {
        EptPriceTag add = BeanUtil.toBean(bo, EptPriceTag.class);
        return toAjax(iEptPriceTagService.save(add));
    }

    /**
     * 修改价签管理
     * @throws IOException 
     */
    @ApiOperation("修改价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @Log(title = "价签管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptPriceTagEditBo bo) throws MalformedURLException {
        // Enhanced by zsj on Sep 29/30，2022 Thu/Fri, begin...
        Long templateId = bo.getTemplateId();
        String strImageInBase64; //Sep 30

        EptTemplate tplBinded = iEptTemplateService.getById(templateId);

        if (tplBinded != null) {
            bo.setImgSrc(tplBinded.getImgSrc());
            strImageInBase64 = ImageBackendingUtils.getBase64OfImageURL(tplBinded.getImgSrc()); //Sep 30
            bo.setTagPhoto(strImageInBase64); //Sep 30
        } else {
            return toAjax(false);
        }
        // Enhanced by zsj on Sep 29/30，2022 Thu/Fri, end

        return toAjax(iEptPriceTagService.updatePriceTag(bo));
    }

    /**
     * 删除价签管理
     */
    @ApiOperation("删除价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:remove')")
    @Log(title = "价签管理" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{tagIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] tagIds) {
        return toAjax(iEptPriceTagService.removeByIds(Arrays.asList(tagIds)));
    }
    
    /**
     * 验证价签code唯一
     */
    @ApiOperation("验证价签code唯一")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @Log(title = "验证价签code唯一", businessType = BusinessType.OTHER)
    @GetMapping("/verifyTagCode")
    public AjaxResult<Boolean> verifyTagCode(EptPriceTagEditBo bo) {
        return AjaxResult.success(iEptPriceTagService.verifyTagCode(bo.getTagId(), bo.getTagCode()));
    }
    
    /**  
    * @author mds 
    * @DateTime 2021年10月13日 上午9:41:23 
    * @serverComment 
    *			商品价签导入模板下载
    * @return         
    */
    @ApiOperation("商品价签导入模板下载")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:import')")
    @Log(title = "商品价签导入模板下载", businessType = BusinessType.OTHER)
    @GetMapping("/downImportTemplate")
    public AjaxResult downImportTemplate() {
        ExcelUtil<EptPriceTagImportVo> util = new ExcelUtil<EptPriceTagImportVo>(EptPriceTagImportVo.class);
        List<EptPriceTagImportVo> list = new ArrayList<>();
        list.add(new EptPriceTagImportVo("12340001","1","1"));
        return util.exportExcel(list, "批量新增价签");
    }
    
    /**  
    * @author mds 
    * @DateTime 2021年10月13日 上午10:51:29 
    * @serverComment 
    *			价签导入
    * @param file
    * @param updateSupport
    * @return
    * @throws Exception         
    */
    @ApiOperation("价签导入")
    @Log(title = "价签管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:import')")
    @PostMapping("/importTags")
    public AjaxResult importTags(MultipartFile file, boolean updateSupport) throws Exception {
	   	LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
	   	String operName = loginUser.getUsername();
	   	ExcelUtil<EptPriceTagImportVo> util = new ExcelUtil<EptPriceTagImportVo>(EptPriceTagImportVo.class);
	    List<EptPriceTagImportVo> tagsList = util.importExcel(file.getInputStream());
	    String message = iEptPriceTagService.importTags(tagsList, updateSupport, operName);
        return AjaxResult.success(message);
    }

    /**
     * 价签商品解绑
     */
    @ApiOperation("价签商品解绑")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:untie')")
    @Log(title = "价签商品解绑" , businessType = BusinessType.UPDATE)
    @PutMapping("/tagGoodsUntie/{tagId}")
    public AjaxResult<Void> tagGoodsUntie(@NotEmpty(message = "主键不能为空")@PathVariable Long tagId) {
        EptPriceTag update = new EptPriceTag();
        update.setTagId(tagId);
        update.setGoodsId(null);
        update.setTemplateId(null);
        update.setTagPhoto(null);
        return toAjax(iEptPriceTagService.updateById(update));
    }

    @PostMapping("/base64ToBmp")
    @ApiOperation("base64转bmp")
    public BufferedImage base64ToBmp(String base64) {
        return ImgUtil.copyImage(ImgUtil.toImage(base64), BufferedImage.TYPE_BYTE_BINARY);
    }

    /**
     * @author zsj
     * 价签模板（商品）绑定
     * @DateTime 2022年9月28日
     * @remark 临时测试用途：价签的图片（地址）暂时采用模板的图片（地址）
     */
    @ApiOperation("价签模板（商品）绑定")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @Log(title = "价签模板（商品）绑定" , businessType = BusinessType.UPDATE)
    @PutMapping("/tagTplBind")
    public AjaxResult<Void> tagTemplateBind(@Validated @RequestBody EptPriceTagEditBo bo) {
        Long templateId = bo.getTemplateId();

        EptTemplate tplBinded = iEptTemplateService.getById(templateId);

        if (tplBinded != null) {
            bo.setImgSrc(tplBinded.getImgSrc());
        } else {
            return toAjax(false);
        }

        return toAjax(iEptPriceTagService.updatePriceTag(bo));
    }
}
