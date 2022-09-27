package com.vanvov.modules.template.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.file.ImageUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.template.bo.EptTemplateAddBo;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.common.utils.qrcode.QRCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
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


    private static final String CHARSET = "utf-8";
    public static final String FORMAT = "JPG";
    // 二维码尺寸
    private static final int QRCODE_SIZE = 300;
    // LOGO宽度
    private static final int LOGO_WIDTH = 60;
    // LOGO高度
    private static final int LOGO_HEIGHT = 60;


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
        EptTemplate add = BeanUtil.toBean(bo, EptTemplate.class);
        return toAjax(iEptTemplateService.saveTemplate(add));
    }

    /**
     * 修改模板管理
     */
    @ApiOperation("修改模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @Log(title = "模板管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptTemplateEditBo bo) {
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
    public AjaxResult<String> previewTpl(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
        String strApplicationContext = serverConfig.getUrl(); //返回诸如：http://localhost:9020/epts-api
        String strImageLoc = iEptTemplateService.previewTemplate(jsonTplMetaData); //如：/profile/upload/2022/09/14/66957dc0-fe47-40b1-89f6-bb6cf4605864.jpg
        //String strBase64ForImage = iEptTemplateService.previewTemplate(jsonTplMetaData);

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
        //return AjaxResult.success("Succeed", strBase64ForImage); //结果如：{"code":200,"data":"data:image/jpeg;base64,/9j/4AAQSkZJRgABAgA......UAf/2Q==","msg":"Succeed"}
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
        String strApplicationContext = serverConfig.getUrl(); //返回诸如：http://localhost:9020/epts-api
        String strImageLoc = iEptTemplateService.previewBarCodes(jsonBarCodesMetaData); //如：/profile/upload/2022/09/21/66957dc0-fe47-40b1-89f6-bb6cf4605864.jpg
        //String strBase64ForImage = iEptTemplateService.previewBarCode(jsonBarCodesMetaData);

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
        //return AjaxResult.success("Succeed", strBase64ForImage); //结果如：{"code":200,"data":"data:image/jpeg;base64,/9j/4AAQSkZJRgABAgA......UAf/2Q==","msg":"Succeed"}
    }
    //创建二维码

    /**
     * @param text 创建二维码
     * @return
     */
    @ApiOperation("创建二维码")
    @PostMapping("/createQrcode")
    public AjaxResult<String> createQrcode(@RequestParam("text") String text) {
        return AjaxResult.success("Succeed", QRCodeUtil.getBase64QRCode(text));
    }

    /**
     * @param bartext 条形码文字
     * @return
     */
    @ApiOperation("创建条形码")
    @PostMapping("/createBarcode")
    public AjaxResult<String> createBarcode(@RequestParam("bartext") String bartext) {
        HashMap<EncodeHintType, Object> m = new HashMap<>();//条形码的参数
        m.put(EncodeHintType.CHARACTER_SET, "utf-8");//设置编码
        m.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);//条形码的容错率,从小到大是L,M,Q,H,条形码的容错率越高越容易扫描
        m.put(EncodeHintType.MARGIN, 0);//条形码的边框宽度
        BufferedImage i = MatrixToImageWriter.toBufferedImage(new Code128Writer().encode(bartext, BarcodeFormat.CODE_128, 100, 20, m));

        return AjaxResult.success("Succeed", ImageUtils.BufferedImageToBase64(i));
    }


    /**
     * @author zsj
     * @DateTime 2022年9月22日 上午8:57:49
     * （单一）条形码预览
     */
    @ApiOperation("（单一）条形码预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewBarCode")
    public AjaxResult<String> previewBarCode(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonBarCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException {
        String strApplicationContext = serverConfig.getUrl(); //...
        String strImageLoc = iEptTemplateService.previewBarCode(jsonBarCodeMetaData); //生成预览条形码

        if (StringUtils.isEmpty(strImageLoc)) {
            strApplicationContext = "";
        }

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
    }

    /**
     * @author zsj
     * @DateTime 2022年9月22日 下午14:23:31
     * （单一）二维码预览
     */
    @ApiOperation("（单一）二维码预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewQrCode")
    public AjaxResult<String> previewQrCode(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonQrCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
        String strApplicationContext = serverConfig.getUrl(); //...
        String strImageLoc = iEptTemplateService.previewQrCode(jsonQrCodeMetaData); //生成预览二维码

        if (StringUtils.isEmpty(strImageLoc)) {
            strApplicationContext = "";
        }

        return AjaxResult.success("Succeed", strApplicationContext + strImageLoc);
    }

    /**
     * @author zsj
     * @DateTime 2022年9月23日 下午12:02:16
     * 保存模板（按照新格式）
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

        String[] dictArrayMapping = iEptTemplateService.getDictValueByTypeLabel(jsonTplMetaData);

        if (dictArrayMapping == null) {
            return toAjax(false);
        }

        EptTemplate tplAdding = new EptTemplate();
        tplAdding.setTemplateId(lngTplId);
        tplAdding.setTemplateName(strTplName);
        tplAdding.setTemplateResolution(dictArrayMapping[0]);
        tplAdding.setTemplateColor(dictArrayMapping[1]);
        tplAdding.setScale(strScale);
        tplAdding.setTemplateData(jsonTplMetaData.toJSONString());

        return toAjax(iEptTemplateService.saveTemplate(tplAdding));
    }

    /**
     * @author zsj
     * @DateTime 2022年9月23日 下午16:58:46
     * 保存模板（按照新格式）
     */
    @ApiOperation("修改模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/editTpl")
    public AjaxResult<Void> editTemplate(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject jsonTplMetaData) {
        JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

        long lngTplId = Long.parseLong(jsonStage.getString("id"));

        String strTplName = jsonStage.getString("name");
        String strScale = jsonStage.getString("scale");

        String[] dictArrayMapping = iEptTemplateService.getDictValueByTypeLabel(jsonTplMetaData);

        if (dictArrayMapping == null) {
            return toAjax(false);
        }

        EptTemplateEditBo tplEditing = new EptTemplateEditBo();
        tplEditing.setTemplateId(lngTplId);
        tplEditing.setTemplateName(strTplName);
        tplEditing.setTemplateResolution(dictArrayMapping[0]);
        tplEditing.setTemplateColor(dictArrayMapping[1]);
        tplEditing.setScale(strScale);
        tplEditing.setTemplateData(jsonTplMetaData.toJSONString());

        return toAjax(iEptTemplateService.updateTemplate(tplEditing));
    }
}
