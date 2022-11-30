package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.*;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.annotation.PackData;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.common.utils.file.MimeTypeUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.bo.EptPriceTagAddBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagBindTemplateVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagTemplateVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.mqtt.client.MqttService;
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
import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.util.*;
import java.util.stream.Collectors;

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
    private final IEptResolutionService iEptResolutionService;

    @Autowired
    private ServerConfig serverConfig;

    @Autowired
    private MqttService mqttService;

    @Autowired
    private IEptTemplateService templateService;

    @Autowired
    private IEptStationService stationService;

    @Autowired
    private IEptResolutionService resolutionService;


    private static final String PREVIEW_IMAGE_FORMAT = "bmp";
    private static final int DEFAULT_ROTATE_DEGREE = -90; //逆时针90度（单位：角度）

    /**
     * 查询价签管理列表
     */
    @ApiOperation("查询价签管理列表")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:list')")
    @GetMapping("/list")
    public TableDataInfo<EptPriceTagVo> list(@Validated EptPriceTagQueryBo bo) {
        ///System.out.println(iEptPriceTagService.queryPageList(bo).toString());
        return iEptPriceTagService.queryPageList(bo);
    }

    /**
     * 导出价签管理列表
     *
     * @return
     */
    @ApiOperation("导出价签管理列表")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:export')")
    @Log(title = "价签管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(@Validated EptPriceTagQueryBo bo) {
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
        EptPriceTagVo vo = BeanUtil.toBean(info, EptPriceTagVo.class);
        if (Validator.isNotNull(info) && Validator.isNotNull(info.getGoodsId())) {
            EptGoods goods = iEptGoodsService.getById(info.getGoodsId());
            if (Validator.isNotNull(goods)) {
                vo.setGoodsName(goods.getGoodsName());
            }
        }
        return AjaxResult.success(vo);
    }

    /**
     * 获取价签管理详细信息（根据价签编码）
     *
     * @author zsj
     * @remark 应用于APP端
     * Developed on Nov 16，2022 Wed 14:46
     */
    @ApiOperation("获取价签管理详细信息（根据价签编码）")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/getTagInfoByCode")
    public AjaxResult<EptPriceTagVo> getTagInfoByCode(@NotNull(message = "价签编码不能为空") String tagCode) {
        EptPriceTag priceTag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();

        EptPriceTagVo priceTagVo = BeanUtil.toBean(priceTag, EptPriceTagVo.class);

        if (Validator.isNotNull(priceTag) && Validator.isNotNull(priceTag.getGoodsId())) {
            EptGoods goods = iEptGoodsService.getById(priceTag.getGoodsId());

            if (Validator.isNotNull(goods)) {
                priceTagVo.setGoodsName(goods.getGoodsName());
            }
        }

        return AjaxResult.success(priceTagVo);
    }

    /**
     * 新增价签管理
     */
    @ApiOperation("新增价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:add')")
    @Log(title = "价签管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptPriceTagAddBo bo) {

        // 批量价签新增（用户在前端选择“批量绑定”模式）[后改由上传excel文件的方式来进行批量新增]
        //Added by zsj on Nov 15, 2022 Tue 10:43 begin ...
        if (ArrayUtil.isNotEmpty(bo.getTagCodes())) {
            List<EptPriceTag> lstPriceTags = new ArrayList<>();

            // 前端循环递增（批量生成）的tagCode，更要注意查重
            QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();

            for (String codeLocal : bo.getTagCodes()) {
                queryWrapper.eq("tag_code", codeLocal);

                if (ObjectUtil.isNull(iEptPriceTagService.getOne(queryWrapper))) {
                    EptPriceTag eptNewOne = BeanUtil.toBean(bo, EptPriceTag.class);

                    eptNewOne.setTagId(IdUtil.getSnowflake(2, 2).nextId());
                    eptNewOne.setTagCode(codeLocal);

                    lstPriceTags.add(eptNewOne);
                }

                queryWrapper.clear();
            }

            if (CollUtil.isNotEmpty(lstPriceTags)) {
                iEptPriceTagService.saveBatch(lstPriceTags);
            }

            return toAjax(true);
        }
        //Added by zsj on Nov 15, 2022 Tue 10:58 end

        // 单个价签新增（代码增强）
        //Added by zsj on Oct 27, 2022 15:30 begin ...
        // 注意，tag_code字段具有唯一性约束，不加控制的话下面save()出错
        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_code", bo.getTagCode());
        EptPriceTag priceTag = iEptPriceTagService.getOne(queryWrapper);

        if (ObjectUtil.isNotNull(priceTag)) {
            return toAjax(true);
        }
        //Added by zsj on Oct 27, 2022 15:35 end

        EptPriceTag add = BeanUtil.toBean(bo, EptPriceTag.class);

        return toAjax(iEptPriceTagService.save(add));
    }

    /**
     * 修改价签管理
     *
     * @throws IOException
     */
    @ApiOperation("修改价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @Log(title = "价签管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptPriceTagEditBo bo) /*throws MalformedURLException*/ {
        // fixme todo

        return toAjax(iEptPriceTagService.updatePriceTag(bo, false));
    }

    /**
     * 删除价签管理
     */
    @ApiOperation("删除价签管理")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:remove')")
    @Log(title = "价签管理", businessType = BusinessType.DELETE)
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
     * @return
     * @author mds
     * @DateTime 2021年10月13日 上午9:41:23
     * @serverComment 商品价签导入模板下载
     */
    @ApiOperation("商品价签导入模板下载")
    // @PreAuthorize("@ss.hasPermi('priceTag:priceTag:import')")
    @Log(title = "商品价签导入模板下载", businessType = BusinessType.OTHER)
    @GetMapping("/downImportTemplate")
    public AjaxResult downImportTemplate() {
        ExcelUtil<EptPriceTagImportVo> util = new ExcelUtil<EptPriceTagImportVo>(EptPriceTagImportVo.class);
        List<EptPriceTagImportVo> list = new ArrayList<>();
        list.add(new EptPriceTagImportVo("12340001", 1L, "1"));
        return util.exportExcel(list, "批量新增价签");
    }

    /**
     * @param file
     * @param updateSupport
     * @return
     * @throws Exception
     * @author mds
     * @DateTime 2021年10月13日 上午10:51:29
     * @serverComment 价签导入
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
    @Log(title = "价签商品解绑", businessType = BusinessType.UPDATE)
    @PutMapping("/tagGoodsUntie/{tagId}")
    public AjaxResult<Void> tagGoodsUntie(@NotEmpty(message = "主键不能为空") @PathVariable Long tagId) {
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
     * 【价签设备管理】->【保存&下发】功能触发
     * @DateTime 2022年9月28日/2022年10月9、12日
     * @remark 注意：
     * 传递来的属性tagPhoto不为null时，【保存&下发】后返回【价签设备管理】|编辑某模板|【批量更新】操作时才能更新与指定模板关联的所有价签的tagPhoto数据（为图片url连接形式）
     */
    @ApiOperation("价签保存与下发")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @Log(title = "价签保存与下发", businessType = BusinessType.UPDATE)
    @PutMapping("/saveAndSend")
    public AjaxResult<Void> saveAndSend(@Validated @RequestBody EptPriceTagEditBo bo) throws MalformedURLException {
        EptPriceTag priceTag = iEptPriceTagService.getById(bo.getTagId());

        //Long goodsId = bo.getGoodsId();
        /*String imgSrc = bo.getImgSrc();
        Long tagResolutionId = bo.getTagResolution();

        if (ObjectUtil.isAllNotEmpty(priceTag*//*, goodsId*//*, imgSrc, tagResolutionId)) {
            EptResolution eptResolution = iEptResolutionService.getById(tagResolutionId);

            if (ObjectUtil.isNotNull(eptResolution)) { //以防万一
                if (eptResolution.getToRotate() == 0) {
                    bo.setTagPhoto(ImageBackendingUtils.getBase64OfImageURL(imgSrc, PREVIEW_IMAGE_FORMAT));
                } else {
                    bo.setTagPhoto(ImageBackendingUtils.getBase64OfImageURL(imgSrc, PREVIEW_IMAGE_FORMAT, true, DEFAULT_ROTATE_DEGREE));
                }
            } else { //兜底策略
                bo.setTagPhoto(ImageBackendingUtils.getBase64OfImageURL(imgSrc, PREVIEW_IMAGE_FORMAT));
            }

            iEptPriceTagService.updatePriceTag(bo, true);

            return toAjax(true); //立即返回，以免前端报“操作超时”的错
        } else {
            return toAjax(false);
        }*/

        // 2022/11/24 HuangYongLang
        if (priceTag == null) {
            return AjaxResult.error("没有ID为[" + bo.getTagId() + "]的价签数据");
        }
        String imgSrc = bo.getImgSrc();
        if (StrUtil.isEmpty(imgSrc)) {
            return AjaxResult.error("价签模板URL为空");
        }
        // 图片分层
        EptResolution resolution = iEptResolutionService.getById(bo.getTagResolution());
        // 图片无需翻转
        if (resolution == null || resolution.getToRotate() == 0) {
            bo.setTagPhoto(ImageDrawUtils.imageToUrl(imgSrc, PREVIEW_IMAGE_FORMAT, 0, String.valueOf(bo.getTagId())));
        } else {
            bo.setTagPhoto(ImageDrawUtils.imageToUrl(imgSrc, PREVIEW_IMAGE_FORMAT, DEFAULT_ROTATE_DEGREE, String.valueOf(bo.getTagId())));
        }

        iEptPriceTagService.updatePriceTag(bo, true);

        return toAjax(true); //立即返回，以免前端报“操作超时”的错

    }

    /**
     * 【设备管理】：将模板与商品）绑定，生成价签实例
     *
     * @return 图片的url和图片的Base64串表示（返给前端显示使用和后续传递给【保存&下发】功能）
     * 0: 整张（彩色）图片的url；1:已拆分为两个图片的Base64串表示（Data URI格式，以#号连接）
     * @author zsj
     * @DateTime 2022年10月02日 23:07
     * @remark 【价签设备管理】中，双击进入某价签绑定窗体，点击左侧模板列表的某个模板时调用此方法
     * 注意：此接口已暂停使用
     */
    @ApiOperation("设备管理-价签-绑定模板、商品")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @Log(title = "设备管理-价签-点击绑定模板（商品）", businessType = BusinessType.UPDATE)
    //@GetMapping("/previewTplWithGoods") //改用下一方法
    public AjaxResult<String[]> tplGoodsEPTBinding(@NotNull(message = "模板标识参数必需") @RequestParam("templateId") Long tplId, @NotNull(message = "商品标识参数必需") @RequestParam("goodsId") Long goodsId) throws WriterException, NoSuchFieldException, IllegalAccessException, IOException {
        String[] strArrayBind = iEptPriceTagService.bindTplAndGoods(tplId, goodsId, false, 0); //最后两个参数暂且硬编码

        if (strArrayBind != null) {
            strArrayBind[0] = serverConfig.getUrlInIP() + strArrayBind[0];
            return AjaxResult.success("Succeed", strArrayBind); //绑定成功，返回数组（第1个元素为图片url，前端直接显示出来；第2个元素为已拆分为两个图片的Base64串表示，以#号连接）
        } else {
            return AjaxResult.error(String.format("%d-%d绑定失败（指定的模板和/或商品可能无效）！", tplId, goodsId), null);
        }
    }

    /**
     * @return 图片的url
     * @author zsj
     * 【设备管理】：将模板与商品）绑定，生成价签实例
     * @DateTime 2022年10月09日 16:39
     * @remark 【价签设备管理】中，双击进入某价签绑定窗体，点击左侧模板列表的某个模板时调用此方法
     */
    @ApiOperation("设备管理-价签-绑定模板、商品")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @PackData
    @Log(title = "设备管理-价签-点击绑定模板（商品）", businessType = BusinessType.UPDATE)
    @GetMapping("/clickTplPreviewWithGoods")
    public Object tplGoodsEPTTie(@NotNull(message = "模板标识参数必需") @RequestParam("templateId") Long tplId, @NotNull(message = "商品标识参数必需") @RequestParam("goodsId") Long goodsId) throws IOException, IllegalAccessException, NoSuchFieldException, WriterException {
        //String strPreviewImageURL = iEptPriceTagService.clickTplPreviewWithGoods(tplId, goodsId);

        // 2022/11/24 HuangYongLang
        EptTemplate template = SpringUtils.getBean(IEptTemplateService.class).getById(tplId);
        JSONObject object = JSONObject.parseObject(template.getTemplateData());

        EptGoods goods = iEptGoodsService.getById(goodsId);
        if (goods == null) throw new CustomException("请先选定商品再执行操作");
        // 商品字段
        List<String> strings = Arrays.stream(ReflectUtil.getFields(EptGoods.class)).map(Field::getName).collect(Collectors.toList());
        // 商品属性
        List<EptGoodsField> fields = SpringUtils.getBean(IEptGoodsFieldService.class).list();

        Map<String, Object> data = new HashMap<>();
        //匹配商品属性名与值
        fields.stream().filter(t -> strings.contains(t.getFieldCode())).forEach(t -> {
            String code = t.getFieldCode();
            String method = String.format("get%s%s", code.toUpperCase().substring(0, 1), code.substring(1));
            data.put(t.getFieldName(), ReflectUtil.invoke(goods, method));
        });

        // 扩展字段
        Map<Long, String> map = SpringUtils.getBean(IEptGoodsFieldService.class).list().stream().collect(Collectors.toMap(EptGoodsField::getFieldId, EptGoodsField::getFieldName, (v1, v2) -> v1));
        // 扩展字段的值
        List<EptGoodsExpand> expands = SpringUtils.getBean(IEptGoodsExpandService.class).list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));

        expands.stream().filter(t -> map.containsKey(t.getFieldId())).forEach(t -> data.put(map.get(t.getFieldId()), t.getValue()));

        // json转image
        BufferedImage image = ImageDrawUtils.json2image(object, data);
        String strPreviewImageURL = ImageDrawUtils.image2Url(image);
        if (strPreviewImageURL != null) {
            strPreviewImageURL = serverConfig.getUrlInIP() + strPreviewImageURL;

            return strPreviewImageURL; //绑定成功，返回字符串（价签图片url）
        }
        throw new CustomException(String.format("%d-%d绑定失败（指定的模板和/或商品可能无效）！", tplId, goodsId));
    }

    /**
     * 统计指定模板下绑定了多少个价签
     *
     * @param tplId 模板标识
     * @return 指定模板下绑定的价签的数量
     * @author zsj
     * @reamark Oct 03, 2022 Mon 16:36
     */
    @ApiOperation("设备管理-价签-统计已绑定价签数量")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @Log(title = "设备管理-价签-统计模板下绑定的价签数量", businessType = BusinessType.UPDATE)
    @GetMapping("/countEPTsUnderTpl")
    public AjaxResult<Long> countEPTsByTplId(@NotNull(message = "模板标识不可或缺") @RequestParam("templateId") Long tplId) {
        return AjaxResult.success("Succeed", iEptPriceTagService.countPriceTagByTplId(tplId));
    }

    /**
     * 价签固件升级
     *
     * @author zsj
     * @remark Nov 17/18，2022 Thu/Fri 17:11/15:22
     */
    @ApiOperation("价签固件升级")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @Log(title = "固件升级", businessType = BusinessType.UPGRADE)
    @GetMapping("/upgradeDevice")
    public AjaxResult<Void> fwUpgrade(@NotNull(message = "固件版本号不可或缺") String fwCode, String[] tagCodes, String upgradeAll) {
        if (ObjectUtil.isAllEmpty(tagCodes, upgradeAll)) {
            return toAjax(false);
        } else if (StrUtil.isNotEmpty(upgradeAll)) {
            if (upgradeAll.equalsIgnoreCase("yes")) {
                return toAjax(iEptPriceTagService.priceTagUpgrade(fwCode, tagCodes, true));
            }
        }

        return toAjax(iEptPriceTagService.priceTagUpgrade(fwCode, tagCodes, false));
    }


    /**
     * @param type 价签模板下载聚合接口 bing:批量绑定模板、import:价签批量导入模板
     * @return
     * @Description
     * @author HuangYongLang
     * @date 2022/11/22 10:18
     */
    @ApiOperation("商品价签批量导入与批量绑定模板下载")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:import')")
    @PackData
    @Log(title = "商品价导入与绑定签模板下载", businessType = BusinessType.OTHER)
    @GetMapping("/template")
    public Object template(@NotNull String type) {
        if ("bind".equals(type)) {
            List<EptTemplate> templates = templateService.list();
            String[] objects = templates.stream().map(EptTemplate::getTemplateName).toArray(String[]::new);
            Map<String, String[]> map = new HashMap<>();
            map.put("模板名称", objects);

            ExcelUtil<EptPriceTagBindTemplateVo> util = new ExcelUtil<>(EptPriceTagBindTemplateVo.class);
            return util.exportTemplate("价签批量绑定", null, map);
        }

        if ("import".equals(type)) {
            String[] station = stationService.list().stream().map(EptStation::getStationName).toArray(String[]::new);
            String[] resolution = resolutionService.list().stream().map(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight())).toArray(String[]::new);
            String[] color = new String[]{"黑白红", "黑白黄", "黑白"};

            Map<String, String[]> map = new HashMap<>();
            map.put("所属基站", station);
            map.put("尺寸", resolution);
            map.put("颜色", color);

            ExcelUtil<EptPriceTagTemplateVo> util = new ExcelUtil<>(EptPriceTagTemplateVo.class);
            return util.exportTemplate("价签批量新增", null, map);
        }

        throw new CustomException("未定义的操作[" + type + "]");
    }

    /**
     * @param file 文件
     * @param type 价签聚合接口 firmware:固件 bing:价签批量绑定、import:价签批量导入
     * @throws Exception
     * @author HuangYongLang
     */
    @ApiOperation("硬件升级、价签批量绑定、价签批量导入")
    @PackData
    @Log(title = "价签管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasAnyPermi('priceTag:priceTag:import')")
    @PostMapping("/upload")
    public Object uploadFile(@NotNull MultipartFile file, @NotNull String type) throws Exception {

        Map<String, Object> ajax = new HashMap<>();
        if ("firmware".equals(type)) {
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(VanvConfig.getProfile(), file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, "upgrade", "upgradedFile.bin");
            String url = serverConfig.getUrl() + fileName;
            ajax.put("fileName", fileName);
            ajax.put("url", url);
            return ajax;
        }

        if ("bind".equals(type)) {
            // todo 处理好批量下发后再对接
            return "SUCCESS[接口尚未完成]";
        }

        if ("import".equals(type)) {
            ExcelUtil<EptPriceTagTemplateVo> util = new ExcelUtil<>(EptPriceTagTemplateVo.class);
            List<EptPriceTagTemplateVo> templateVos = util.importExcel(file.getInputStream());
            // 原有价签
            Map<String, EptPriceTag> collect = iEptPriceTagService.list().stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v2));
            // 基站
            Map<String, Long> stations = stationService.list().stream().collect(Collectors.toMap(EptStation::getStationName, EptStation::getStationId, (v1, v2) -> v1));
            // 尺寸
            Map<String, Long> resolution = resolutionService.list().stream().collect(Collectors.toMap(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight()), EptResolution::getResolutionId, (v1, v2) -> v2));
            // 匹配尺寸Id与基站Id
            List<EptPriceTag> tags = templateVos.stream().map(t -> {
                // 默认新增价签
                EptPriceTag tag = new EptPriceTag();
                tag.setTagCode(t.getTagCode());
                // 已存在价签
                if (collect.containsKey(t.getTagCode())) {
                    tag = BeanUtil.toBean(collect.get(t.getTagCode()), EptPriceTag.class);
                }
                tag.setStationId(stations.get(t.getStationName()));
                tag.setTagResolution(resolution.get(t.getResolution()));
                tag.setTagColor(t.getColor());

                return tag;
            }).collect(Collectors.toList());

            StringBuilder builder = new StringBuilder();
            int count = 0;
            for (EptPriceTag tag : tags) {
                if (!iEptPriceTagService.saveOrUpdate(tag)) {
                    builder.append("<br/>").append("、价签 ").append(tag.getTagCode()).append(" 导入失败");
                    count++;
                }
            }

            if (count == 0) return AjaxResult.success("价签已全部导入成功");

            return "价签导入失败，共" + count + "条,详细信息如下:" + builder.toString();
        }

        throw new CustomException("未定义的操作[" + type + "]");
    }

}