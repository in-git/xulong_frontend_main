package com.vanvov.modules.template.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.DictUtils;
import com.vanvov.common.utils.file.ImageBackendingUtils;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.template.bo.EptTemplateAddBo;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.*;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.template.vo.TagPhotoVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 模板管理Controller
 *
 * @author vanv
 * @date 2022-03-11
 */
@Api(value = "模板管理控制器", tags = {"模板管理管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/template/template")
public class EptTemplateController extends BaseController {

    private final IEptTemplateService iEptTemplateService;
    private final IEptGoodsService iEptGoodsService;
    private final IEptPriceTagService iEptPriceTagService;
    private final IEptResolutionService iEptResolutionService;

    private static final String CHARSET = "utf-8";

    public static final String FORMAT = "JPG";
    // 二维码尺寸
    private static final int QRCODE_SIZE = 300;
    // LOGO宽度
    private static final int LOGO_WIDTH = 60;
    // LOGO高度
    private static final int LOGO_HEIGHT = 60;

    private static final String PREVIEW_IMAGE_FORMAT = "bmp";
    private static final int DEFAULT_ROTATE_DEGREE = -90; //逆时针90度（单位：角度）

    @Autowired
    private ServerConfig serverConfig;

    /**
     * 查询模板管理列表
     */
    @ApiOperation("查询模板管理列表")
    @PreAuthorize("@ss.hasPermi('template:template:list')")
    @GetMapping("/list")
    public TableDataInfo<EptTemplateVo> list(@Validated EptTemplateQueryBo bo) {
        return iEptTemplateService.queryPageList(bo);
    }

    /**
     * 导出模板管理列表
     */
    @ApiOperation("导出模板管理列表")
    @PreAuthorize("@ss.hasPermi('template:template:export')")
    @Log(title = "模板管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptTemplateVo> export(@Validated EptTemplateQueryBo bo) {
        List<EptTemplateVo> list = iEptTemplateService.queryList(bo);
        ExcelUtil<EptTemplateVo> util = new ExcelUtil<EptTemplateVo>(EptTemplateVo.class);
        return util.exportExcel(list, "模板管理");
    }

    /**
     * 获取模板管理详细信息
     */
    @ApiOperation("获取模板管理详细信息")
    @PreAuthorize("@ss.hasPermi('template:template:query')")
    @GetMapping("/{id}")
    public AjaxResult<EptTemplateVo> getInfo(@NotNull(message = "主键不能为空")
                                             @PathVariable("id") Long id) {
        EptTemplate info = iEptTemplateService.getById(id);
        EptTemplateVo vo = null;
        if (Objects.nonNull(info)) {
            if (StrUtil.equals(info.getTemplateData(), "{}")) {
                //当TemplateData为""或null时数据库会报错
                info.setTemplateData(null);
            }
            List<EptGoodsVo> goodsVos = iEptGoodsService.findGoodsByTemplateId(info.getTemplateId());
            vo = BeanUtil.toBean(info, EptTemplateVo.class);
            vo.setGoodsVos(goodsVos);
        }
        return AjaxResult.success(vo);
    }

    /**
     * 新增模板管理
     */
    @ApiOperation("新增模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptTemplateAddBo bo) {
        // 需求修改：新增时，如果已存在相同名称的模板，则自动变为覆盖/修改已存在的模板（Oct 28, 2022 Fri 11:18/11:29）
        String tplName = bo.getTemplateName();
        QueryWrapper<EptTemplate> tplQryWrapper = new QueryWrapper<>();
        tplQryWrapper.eq("template_name", tplName);
        EptTemplate one = iEptTemplateService.getOne(tplQryWrapper);

        if (ObjectUtil.isNull(one)) {
            EptTemplate add = BeanUtil.toBean(bo, EptTemplate.class); //原逻辑
            return toAjax(iEptTemplateService.saveTemplate(add)); //...
        } else {
            Long tplId = one.getTemplateId(); //已有同名模板的id

            EptTemplate template = BeanUtil.toBean(bo, EptTemplate.class);
            template.setTemplateId(tplId);

            return toAjax(iEptTemplateService.saveTemplate(template));
        }
    }

    /**
     * 修改模板管理
     *
     * @remark 预览后的【保存】功能触发
     */
    @ApiOperation("修改模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @Log(title = "模板管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptTemplateEditBo bo) {
        // todo:-待确认bo的imgSrc属性已设置，否则（根据目前对imgSrc属性的注解）对应的imgSrc属字段将被置空
        return toAjax(iEptTemplateService.updateTemplate(bo));
    }

    /**
     * 删除模板管理
     */
    @ApiOperation("删除模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:remove')")
    @Log(title = "模板管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                   @PathVariable Long[] ids) {
        return toAjax(iEptTemplateService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * @author zsj
     * @DateTime 2022年9月13日 上午11:28:39
     * 模板预览
     */
    @ApiOperation("模板预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewTpl")
    public AjaxResult<String> previewTpl(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException, InvocationTargetException {
        String strApplicationContext = serverConfig.getUrlInIP(); //getUrl()则返回诸如：http://localhost:9020/epts-api
        //  String strImageLoc = iEptTemplateService.previewTemplate(jsonTplMetaData); //如：/profile/upload/2022/09/14/66957dc0-fe47-40b1-89f6-bb6cf4605864.jpg

        // return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);

        // 2022/11/23 HuangYongLang
        BufferedImage image = ImageDrawUtils.json2image(jsonTplMetaData,null);
        return AjaxResult.success("Succeed", strApplicationContext + ImageDrawUtils.writeImage(image));
    }

    /**
     * @author zsj
     * @DateTime 2022年9月21日 下午15:18:39
     * （复合）条形码预览
     */
    @ApiOperation("（复合）条形码预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewBarCodes")
    public AjaxResult<String> previewBarCodes(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonBarCodesMetaData) throws IllegalAccessException, NoSuchFieldException, IOException {
        String strApplicationContext = serverConfig.getUrlInIP(); //...
        String strImageLoc = iEptTemplateService.previewBarCodes(jsonBarCodesMetaData); //...
        //String strBase64ForImage = iEptTemplateService.previewBarCode(jsonBarCodesMetaData);

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
        //return AjaxResult.success("Succeed", strBase64ForImage); //...
    }

    /**
     * @author zsj
     * @DateTime 2022年9月22日 上午8:57:49
     * 拖拽，生成、预览条形码
     */
    @ApiOperation("拖拽，生成、预览条形码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewBarCode")
    public AjaxResult<String> previewBarCode(@NotEmpty(message = "条形码定义数据不能为空") @RequestBody JSONObject jsonBarCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException {
        String strApplicationContext = serverConfig.getUrlInIP(); //...
        String strImageLoc = iEptTemplateService.previewBarCode(jsonBarCodeMetaData); //生成预览条形码

        if (StringUtils.isEmpty(strImageLoc)) {
            strApplicationContext = "";
        }

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
    }

    /**
     * @author zsj
     * @DateTime 2022年9月22日 下午14:23:31
     * 拖拽，生成、预览二维码
     */
    @ApiOperation("拖拽，生成、预览二维码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewQrCode")
    public AjaxResult<String> previewQrCode(@NotEmpty(message = "二维码定义数据不能为空") @RequestBody JSONObject jsonQrCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
        String strApplicationContext = serverConfig.getUrlInIP(); //...
        String strImageLoc = iEptTemplateService.previewQrCode(jsonQrCodeMetaData); //生成预览二维码

        if (StringUtils.isEmpty(strImageLoc)) {
            strApplicationContext = "";
        }

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
    }

    /**
     * @author zsj
     * @DateTime 2022年9月23日 下午12:02:16
     * 新增模板（按照修改后的新外观）
     * @remark 注意：前端页面暂不直接调用此接口
     */
    @ApiOperation("新增模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/addTpl")
    public AjaxResult<Void> addTemplate(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) {
        JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

        String str19Digits = RandomStringUtils.randomNumeric(19);

        // java的long型整数的最大值为9223372036854775807，下面产生的19位随机数有可能大于这个数
        while (str19Digits.compareTo(String.valueOf(Long.MAX_VALUE)) >= 0) {
            str19Digits = RandomStringUtils.randomNumeric(19);
        }

        long lngTplId = Long.parseLong(str19Digits);

        String strTplName = jsonStage.getString("name");
        String strScale = jsonStage.getString("scale");
        String strImgSrc = jsonStage.getString("imgSrc");

        String[] dictArrayMapping = iEptTemplateService.getDictValueByTypeLabel(jsonTplMetaData);

        if (dictArrayMapping == null) {
            return toAjax(false);
        }

        EptTemplate tplAdding = new EptTemplate();
        tplAdding.setTemplateId(lngTplId);
        tplAdding.setTemplateName(strTplName);
        tplAdding.setTemplateResolution(Long.valueOf(dictArrayMapping[0]));
        tplAdding.setTemplateColor(dictArrayMapping[1]);
        tplAdding.setScale(strScale);
        tplAdding.setImgSrc(strImgSrc);
        tplAdding.setTemplateData(jsonTplMetaData.toJSONString());

        return toAjax(iEptTemplateService.saveTemplate(tplAdding));
    }

    /**
     * @author zsj
     * @DateTime 2022年9月23日 下午16:58:46
     * 保存模板操作（按照修改后外观），由“修改模板”业务的【保存】或者【批量更新】功能调用
     */
    @ApiOperation("修改模板-批量更新")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @Log(title = "修改模板-批量更新", businessType = BusinessType.UPDATE)
    @PutMapping("/batchUpdateByTpl")
    public AjaxResult<Void> batchUpdateByTpl(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) throws IOException, WriterException, NoSuchFieldException, IllegalAccessException {
        JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

        Long lngTplId = jsonStage.getLong("id");
        String strTplName = jsonStage.getString("name");
        String strScale = jsonStage.getString("scale");
        String strImgSrc = jsonStage.getString("imgSrc");
        Long lngResolution = jsonStage.getLong("templateResolution");
        String strColor = jsonStage.getString("deviceColor");

        if (!ObjectUtil.isAllNotEmpty(lngTplId, strImgSrc, lngResolution)/* || (dictArrayMapping == null)*/) {
            return toAjax(false);
        }

        EptTemplate tplToBeEdited = iEptTemplateService.getById(lngTplId);

        if (tplToBeEdited == null) {
            return toAjax(false);
        }

        tplToBeEdited.setTemplateData(jsonTplMetaData.toJSONString());
        tplToBeEdited.setImgSrc(strImgSrc);

        if (!iEptTemplateService.updateById(tplToBeEdited)) { //先更新掉模板的定义数据（下面.bindTplAndGoods()方法中会调取此数据）
            return toAjax(false);
        }

        EptResolution resolution = iEptResolutionService.getById(lngResolution);

        //String[] dictArrayMapping = iEptTemplateService.getDictValueByTypeLabel(jsonTplMetaData);

        //Oct 09，2022 Sun 10:02/10:53 begin
        List<TagPhotoVo> tagPricePhotos = iEptTemplateService.getTagPricePhotos(lngTplId);

        String strBase64 = ImageBackendingUtils.genBase64ForPreviewField(strImgSrc, PREVIEW_IMAGE_FORMAT); //（最新的）模板图片Base64串（静态）

        Long lngGoodsId, lngPriceTagId;
        String[] strArrayUrlBase64; //用于存放两个信息-0: 绑定了商品的整张（彩色）图片的url；1:已拆分为两个图片的Base64串表示（Data URI格式，以#号连接）
        int iToRotate = 0; //默认为横放

        if (ObjectUtil.isNotNull(resolution)) {
            iToRotate = resolution.getToRotate();
        }

        List<EptPriceTag> lstPriceTags = new ArrayList<>(); //Nov 07, 2022 Mon 14:54

        for (TagPhotoVo tpvLocal : tagPricePhotos) {
            lngGoodsId = tpvLocal.getGoodsId();
            lngPriceTagId = tpvLocal.getTagId();
            EptPriceTag priceTag = iEptPriceTagService.getById(lngPriceTagId); //Nov 07, 2022 Mon 14:55

            if (iToRotate == 0) {
                strArrayUrlBase64 = iEptPriceTagService.bindTplAndGoods(lngTplId, lngGoodsId, false, 0);
            } else {
                strArrayUrlBase64 = iEptPriceTagService.bindTplAndGoods(lngTplId, lngGoodsId, true, DEFAULT_ROTATE_DEGREE);
            }

            tpvLocal.setTagPhoto(strArrayUrlBase64[1]);

            // 届时显示（预览）价签时，还须显示原图（横向，不翻转），所以，imgSrc应保存为原图（Oct 15，2022 Sat/Oct 17，2022 Mon）
            if (iToRotate != 0) {
                strArrayUrlBase64 = iEptPriceTagService.bindTplAndGoods(lngTplId, lngGoodsId, false, 0); //原图（填充了商品数据的）
            }
            // 此时，strArrayUrlBase64[0]里面持有的可能是反转的图片（竖直）或者原始的图片（水平）
            //iEptPriceTagService.lambdaUpdate().set(EptPriceTag::getImgSrc, strArrayUrlBase64[0]).eq(EptPriceTag::getTagId, lngPriceTagId).update(); //屏蔽 on Nov 07, 2022 Mon 14:57
            priceTag.setImgSrc(strArrayUrlBase64[0]); //Nov 07, 2022 Mon 14:57
            lstPriceTags.add(priceTag); //Nov 07, 2022 Mon 14:57
        }
        //Oct 09，2022 Sun 10:02/11:02 end

        iEptPriceTagService.updateBatchById(lstPriceTags); //Nov 07, 2022 Mon 14:59

        EptTemplateEditBo tplEditBo = BeanUtil.toBean(tplToBeEdited, EptTemplateEditBo.class);

        tplEditBo.setTemplateName(strTplName);
        //tplEditBo.setTemplateResolution(dictArrayMapping[0]);
        //tplEditBo.setTemplateColor(dictArrayMapping[1]);
        tplEditBo.setTemplateResolution(lngResolution);
        tplEditBo.setTemplateColor(strColor);
        tplEditBo.setScale(strScale);
        //Oct 02，2022 Sun 17:22/20:26， Oct 09，2022 Sun 10:00 begin
        tplEditBo.setPreview(strBase64);
        tplEditBo.setTagPhotos(tagPricePhotos);
        //Oct 02，2022 Sun 17:22/20:48， Oct 09，2022 Sun 10:00 end

        // 而要求参数为EptTemplate类型的（内置方法）有：updateById()/saveOrUpdate()等
        //return toAjax(iEptTemplateService.updateTemplate(tplEditBo)); //前置处理后，与edit()保持一致

        // 试图改善页面显示的“系统接口请求超时”提示
        iEptTemplateService.updateTemplate(tplEditBo);
        return toAjax(true);
    }

    /**
     * @author zsj
     * @DateTime 2022年10月8日 下午16:30:39
     * @remark 预览后的【保存】功能触发
     * （2022-10-10澄清为）调用场景：【模板管理】新增->（绘制）->预览|保存
     * 注意：实际上是新增模板的时候，调用此接口！
     */
    @ApiOperation("保存模板")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/saveTpl")
    public AjaxResult<Void> saveTemplate(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) throws MalformedURLException {
        JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

        long lngTplId = RandomUtils.nextLong(); //Long.parseLong(jsonStage.getString("id")); //既然是新增场景使用，那么id由后端生成

        // 查重（避过生成已存在的模板id）
        while (iEptTemplateService.getById(lngTplId) != null) {
            lngTplId = RandomUtils.nextLong();
        }

        String strTplName = jsonStage.getString("name");
        String strScale = jsonStage.getString("scale");
        String strImgSrc = jsonStage.getString("imgSrc");
        Long lngResolution = jsonStage.getLong("templateResolution");
        String strColor = jsonStage.getString("deviceColor");

        //String[] dictArrayMapping = iEptTemplateService.getDictValueByTypeLabel(jsonTplMetaData);

        //if (dictArrayMapping == null) {
        //return toAjax(false);
        //}

        if (!ObjectUtil.isAllNotEmpty(lngResolution, strColor, strImgSrc)) { //分辨率和颜色是必填信息（且无缺省值），下面代码会用到strImgSrc
            return toAjax(false);
        }

        EptTemplate eptTemplate = new EptTemplate();

        eptTemplate.setTemplateId(lngTplId);
        eptTemplate.setTemplateName(strTplName);
        //eptTemplate.setTemplateResolution(dictArrayMapping[0]);
        //eptTemplate.setTemplateColor(dictArrayMapping[1]);
        eptTemplate.setTemplateResolution(lngResolution);
        eptTemplate.setTemplateColor(strColor);
        eptTemplate.setScale(strScale);
        eptTemplate.setImgSrc(strImgSrc);
        eptTemplate.setTemplateData(jsonTplMetaData.toJSONString());
        eptTemplate.setPreview(ImageBackendingUtils.genBase64ForPreviewField(strImgSrc, PREVIEW_IMAGE_FORMAT));

        return toAjax(iEptTemplateService.saveOrUpdate(eptTemplate));
    }

    /**
     * @author zsj
     * @DateTime 2022年10月10日 下午13:41:37
     * @remark 预览后的【保存】功能触发
     * （2022-10-10澄清为）调用场景：【模板管理】新增->（绘制）->预览|保存
     * 实际上讲，是新增模板的时候，调用此接口
     * 注意：不使用此接口
     */
    @ApiOperation("保存模板")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    //@PostMapping("/saveTpl")
    public AjaxResult<Void> newTemplate(@Validated @RequestBody EptTemplateAddBo bo) throws MalformedURLException {
        EptTemplate add = BeanUtil.toBean(bo, EptTemplate.class);

        Long strResolution = bo.getTemplateResolution();
        String strColor = bo.getTemplateColor();

        String strResolutionValue = DictUtils.getDictValue("tag_resolution", strResolution.toString());
        String strColorValue = DictUtils.getDictValue("tag_color", strColor);

        add.setTemplateResolution(Long.valueOf(strResolutionValue));
        add.setTemplateColor(strColorValue);
        add.setPreview(ImageBackendingUtils.genBase64ForPreviewField(bo.getImgSrc(), PREVIEW_IMAGE_FORMAT));

        return toAjax(iEptTemplateService.saveTemplate(add));
    }


    /**
     * 仅作测试用途-参数接收对象改造
     *
     * @param tpl 前端提交的json格式数据
     * @return 预览模板本身（为了直观演示）
     * @author zsj
     * @datetime Oct 13，2022 Thu AM
     * @remark 初步结论：模板预览，不适用这种使用业务对象接收前端json数据的场景（绘制图形的类型/顺序不能事先确定）
     * todo:-接收对象定义为一个“大而全”的类型
     */
    @PostMapping("/tplPreviewing")
    public AjaxResult<PreviewingTemplate> tplPreviewing(@Validated @RequestBody PreviewingTemplate tpl) {
        System.out.println("tpl.getStage().getDeviceColor()=" + tpl.getStage().getDeviceColor()); //黑白红

        Zone zoneShape = tpl.getTemplateList().get(0);
        String zoneType = zoneShape.getType();

        if (zoneType.equals("rect")) {
            Shape shape = BeanUtil.toBean(zoneShape, Shape.class); //(Shape)zoneShape; //cannot be cast to

            System.out.println("shape.getBgcolor()=" + shape.getBgcolor()); //red（来自父类Zone）
            System.out.println("shape.getFontFamily()=" + shape.getFontFamily()); //null
            System.out.println("shape.getBorderStyle()=" + shape.getBorderStyle()); //null
        }

        Zone zoneBarcode = tpl.getTemplateList().get(2);
        zoneType = zoneBarcode.getType();

        if (zoneType.equals("barcode")) {
            BarCode barcode = BeanUtil.toBean(zoneBarcode, BarCode.class); //(BarCode)zoneBarcode; //...

            //System.out.println("barcode.getBarcodeConfig().isShowText()=" + barcode.getBarcodeConfig().isShowText()); //NullPointerException
            //System.out.println("barcode.getBarcodeConfig().getBartext()=" + barcode.getBarcodeConfig().getBartext()); //...
            System.out.println("barcode.isShow()=" + barcode.isShow()); //true（来自父类Zone）
            System.out.println("barcode.getDesc()=" + barcode.getDesc()); //条形码（来自父类Zone）
        }

        return AjaxResult.success("Looks well", tpl);
    }

    /**
     * 仅作（临时）测试用途
     *
     * @param stage 前端提交的json格式数据（对应着Stage对象的属性）
     * @return 预览模板本身的JSON字符串
     * @author zsj
     * @datetime Oct 13，2022 Thu PM
     * @remark ...
     */
    @PostMapping("/bo2JSON")
    public AjaxResult<String> bo2JSON(@Validated @RequestBody Stage stage) {
        String strJSON = JSON.toJSONString(stage);

        System.out.println(strJSON);

        return AjaxResult.success("Looks well", strJSON);
    }
}
