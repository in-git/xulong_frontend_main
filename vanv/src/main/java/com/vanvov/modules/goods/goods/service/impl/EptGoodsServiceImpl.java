package com.vanvov.modules.goods.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.ImageBackendingUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.service.impl.RegionComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品信息Service业务层处理
 *
 * @author vanv
 * @date 2021-10-09
 */
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {

    @Autowired
    private IEptGoodsExpandService iEptGoodsExpandService;
    @Autowired
    private IEptPriceTagService iEptPriceTagService;
    @Autowired
    private IEptTemplateService iEptTemplateService;
    @Autowired
    private IEptResolutionService iEptResolutionService;
    @Autowired
    private IEptGoodsService iEptGoodsService;
    @Autowired
    private IEptGoodsFieldService iEptGoodsFieldService;

    @Autowired
    private ServerConfig serverConfig;

    private static final String PREVIEW_IMAGE_FORMAT = "bmp";
    private static final int DEFAULT_ROTATE_DEGREE = -90; //逆时针90度（单位：角度）

    @Override
    public TableDataInfo<EptGoodsVo> queryPageList(EptGoodsQueryBo bo) {
        Page<EptGoodsVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptGoodsVo> queryList(EptGoodsQueryBo bo) {
        Page<EptGoodsVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public List<EptGoodsVo> findGoods() {
        // TODO Auto-generated method stub
        return this.baseMapper.findGoods();
    }

    @Override
    public String importGoods(List<EptGoodsImportTemplateVo> goodsList, Boolean isUpdateSupport, String operName) {
        if (CollUtil.isEmpty(goodsList)) {
            throw new CustomException("导入商品数据不能为空！");
        }

        // 扩展字段名称
        List<EptGoodsField> fields = iEptGoodsFieldService.findGoodsExpandFields();
        // 有效的扩展字段
        Map<String, Long> map = fields.stream().filter(t -> "0".equals(t.getStatus())).collect(Collectors.toMap(EptGoodsField::getFieldName, EptGoodsField::getFieldId, (v1, v2) -> v1));

        int rowNum = 1;
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptGoodsImportTemplateVo goods : goodsList) {
            ++rowNum;
            if (goods == null || StrUtil.isBlank(goods.getGoodsName()) || StrUtil.isBlank(goods.getBarCode()) || goods.getRetailPrice() == null) {
                throw new CustomException("导入失败<br/>第" + rowNum + "行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            // 扩展内容
            Map<String, String> expands = goods.getExpands();
            try {
                // 验证是否存在这个商品
                LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptGoods::getBarCode, goods.getBarCode());
                EptGoods eptGoods = baseMapper.selectOne(wrapper);
                if (Validator.isNull(eptGoods)) {
                    EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                    tGoods.setCreateBy(operName);
                    baseMapper.insert(tGoods);

                    // 新增扩展字段
                    if (expands != null) {
                        List<EptGoodsExpand> expandList = new ArrayList<>();
                        for (Map.Entry<String, String> entry : expands.entrySet()) {
                            EptGoodsExpand expand = new EptGoodsExpand();
                            expand.setGoodsId(tGoods.getGoodsId());
                            expand.setFieldId(map.get(entry.getKey()));
                            expand.setValue(String.valueOf(entry.getValue()));
                            expandList.add(expand);
                        }
                        if (!iEptGoodsExpandService.saveBatch(expandList)) {
                            failureMsg.append("<br/>").append("、商品").append(goods.getGoodsName()).append(" 扩展属性导入失败");
                        }
                    }

                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、商品 ").append(goods.getGoodsName()).append(" 导入成功");
                } else if (isUpdateSupport) {
                    EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                    tGoods.setUpdateBy(operName);
                    tGoods.setGoodsId(eptGoods.getGoodsId());
                    baseMapper.updateById(tGoods);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、商品 ").append(goods.getGoodsName()).append(" 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、商品 ").append(goods.getGoodsName()).append(" 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、商品 " + goods.getGoodsName() + " 导入失败：";
                failureMsg.append(msg).append(e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public String batchChangePrice(List<EptGoodsPriceTemplateVo> goodsList, Boolean isUpdateSupport, String operName) {
        // TODO Auto-generated method stub
        if (CollUtil.isEmpty(goodsList)) {
            throw new CustomException("导入商品数据不能为空！");
        }
        int rowNum = 1;
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptGoodsPriceTemplateVo goods : goodsList) {
            ++rowNum;
            if (goods == null || StrUtil.isBlank(goods.getBarCode()) || goods.getRetailPrice() == null) {
                throw new CustomException("导入失败<br/>第" + rowNum + "行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            try {
                // 验证是否存在这个商品
                LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptGoods::getBarCode, goods.getBarCode());
                EptGoods eptGoods = baseMapper.selectOne(wrapper);
                if (Validator.isNotNull(eptGoods)) {
                    EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                    tGoods.setUpdateBy(operName);
                    tGoods.setGoodsId(eptGoods.getGoodsId());
                    baseMapper.updateById(tGoods);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、商品条形码 " + goods.getBarCode() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、商品条形码 " + goods.getBarCode() + " 不存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、商品条形码 " + goods.getBarCode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public boolean verifyBarCode(Long goodsId, String barCode) {
        // TODO Auto-generated method stub
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoods::getBarCode, barCode);
        wrapper.ne((goodsId != null && goodsId > 0), EptGoods::getGoodsId, goodsId);
        Integer count = baseMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public List<EptGoodsVo> findGoodsByTemplateId(Long templateId) {
        // TODO Auto-generated method stub
        List<EptGoodsVo> vos = this.baseMapper.findGoodsByTemplateId(templateId);
        if (CollUtil.isNotEmpty(vos)) {
            for (EptGoodsVo vo : vos) {
                vo.setExpands(iEptGoodsExpandService.findExpandGoodsId(vo.getGoodsId(), false));
            }
        }
        return vos;
    }

    /**
     * @param goodsId 商品标识
     * @return 是否成功更新
     * @author zsj
     * @DateTime 2022年10月27日 上午09:26
     * @serverComment 根据（修改过其信息的）商品Id批量更新与之关联的价签的图片相关信息（随后下发、刷新价签设备）
     */
    @Override
    public boolean batchUpdateEPTbyGoodsId(Long goodsId) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException {
        QueryWrapper<EptPriceTag> eptQueryWrapper = new QueryWrapper<>();
        eptQueryWrapper.eq("goods_id", goodsId);

        List<EptPriceTag> lstPriceTag = iEptPriceTagService.list(eptQueryWrapper);

        for (EptPriceTag priceTag : lstPriceTag) {
            Long tplId = priceTag.getTemplateId();
            Long resolutionId = priceTag.getTagResolution();

            EptTemplate template = iEptTemplateService.getById(tplId); //取得此模板的元数据（定义信息）
            EptResolution resolution = iEptResolutionService.getById(resolutionId);

            // 生成写入图片文件的路径及其url
            String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

            // 若图片待保存的路径生成失败或者收到的模板标识不是有效的，再或者未指定尺寸信息，则直接返回null
            if (strArrayPrepared == null) {
                return false;
            }

            if (!ObjectUtil.isAllNotEmpty(template, resolution)) {
                continue;
            }

            strArrayPrepared[1] = serverConfig.getUrlInIP() + strArrayPrepared[1]; //更新元素值

            // 对于提供的商品，获取模板中需要的商品属性并填充对应位置的动态文本，生成图片，返回其url和Base64串
            String tplData = template.getTemplateData(); //取得此模板的元数据（定义信息）
            boolean toRotate = resolution.getToRotate() == 1;

            EptGoods goods = iEptGoodsService.getById(goodsId);

            JSONObject jsonTplMetaData = JSONObject.parseObject(tplData);

            JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

            int iTplWidth = jsonStage.getIntValue("w");
            int iTplHeight = jsonStage.getIntValue("h");

            // 1.处理（底图）模板的描绘......

            // 新建画布（底图）
            BufferedImage image = new BufferedImage(iTplWidth, iTplHeight, BufferedImage.TYPE_INT_BGR);

            // 创建画笔
            Graphics2D g2D = image.createGraphics();

            // 为模板画（白色）背景色（默认黑色）
            g2D.setColor(Color.WHITE);
            g2D.fillRect(0, 0, iTplWidth, iTplHeight);
            g2D.dispose(); //释放画笔资源（下面的每个绘制方法中，自行再次获取）

            // 2.处理内嵌图形（文本）、条形码、二维码等的描绘......

            String strShapeType; //形状类别

            List<EmbeddedRegion> templateList = jsonTplMetaData.getJSONArray("templateList").toJavaList(EmbeddedRegion.class);
            templateList.sort(new RegionComparator()); //按照层级（zOrder）排序

            //=====对于每个内嵌图形逐一处理...=====

            for (EmbeddedRegion regionLocal : templateList) {
                strShapeType = regionLocal.getShapeClass().toLowerCase(); //jsonImgData.getString("class");

                if (strShapeType.equals("rect")) {
                    image = ImageBackendingUtils.shapeDraw(image, regionLocal);
                    continue;
                }

                if (strShapeType.equals("text")) {
                    image = ImageBackendingUtils.textDraw(image, regionLocal);
                    continue;
                }

                if (strShapeType.equals("d-text")) {
                    // 如果提供的商品确实存在，那么获取此商品所需（动态展示）的属性信息，动态设置为待绘画的文本
                    try {
                        String strAttriName = regionLocal.getFieldCode();
                        String strFirstLetter = strAttriName.split("")[0];
                        String strMethodName = "get" + strAttriName.replaceFirst(strFirstLetter, strFirstLetter.toUpperCase());
                        ///Method getterMethod = EptGoods.class.getDeclaredMethod(strMethodName); //此调法，对于商品扩展字段如ASZ会报错
                        String strText = "";

                        Method goodsMethod = ReflectUtil.getMethodByName(EptGoods.class, true, strMethodName); //方法名不存在也不会报错

                        if (ObjectUtil.isNull(goodsMethod)) {
                            EptGoodsField goodsField = iEptGoodsFieldService.getOne(new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getFieldCode, strAttriName));
                            Long lngFieldId = goodsField.getFieldId();

                            EptGoodsExpand goodsExpand = iEptGoodsExpandService.getOne(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goodsId).eq(EptGoodsExpand::getFieldId, lngFieldId));

                            if (ObjectUtil.isNotNull(goodsExpand)) {
                                strText = goodsExpand.getValue();
                            }
                        } else {
                            strText = goodsMethod.invoke(goods).toString();
                        }

                        if (StrUtil.isEmpty(strText)) {
                            continue;
                        }

                        regionLocal.setText(strText); //动态文本的占位被实际商品信息替换
                    } catch (InvocationTargetException e) {
                        e.printStackTrace(System.err);
                    }

                    image = ImageBackendingUtils.textDraw(image, regionLocal);
                    continue;
                }

                if (strShapeType.contains("barcode")) {
                    if (strShapeType.equalsIgnoreCase("d-barcode")) { //若是动态条形码，则填充region的text属性为给定商品的“条形码”字段信息
                        regionLocal.setText(goods.getBarCode());
                    }

                    image = ImageBackendingUtils.barcodeDraw(image, regionLocal);
                    continue;
                }

                if (strShapeType.contains("qrcode")) {
                    if (strShapeType.equalsIgnoreCase("d-qrcode")) { //若是动态二维码，则填充region的text属性为给定商品的“二维码URL”字段信息
                        regionLocal.setText(goods.getQrcodeUrl());
                    }

                    image = ImageBackendingUtils.qrcodeDraw(image, regionLocal);
                }
            }

            if (toRotate) {
                image = (BufferedImage) ImgUtil.rotate(image, DEFAULT_ROTATE_DEGREE);
            }

            ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));

            String filePath = VanvConfig.getUploadPath();
            String strBase64 = ImageBackendingUtils.getBase64OfBufferedImage(image, PREVIEW_IMAGE_FORMAT);
            String fileName = FileUploadUtils.uploadBase64(filePath, strBase64, serverConfig.getUrlInIP(), priceTag.getTagId());

            priceTag.setTagPhoto(fileName);

            // 须在价签的imgSrc属性保存水平（横向）图片的url ...
            if (toRotate) {
                strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);
                image = (BufferedImage) ImgUtil.rotate(image, DEFAULT_ROTATE_DEGREE * -1); //-90度->90度，亦即回归本位
                ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));
            }
            priceTag.setImgSrc(strArrayPrepared[1]);

            iEptPriceTagService.updateById(priceTag);
        }

        return true;
    }

    /**
     * @author zsj
     * @DateTime 2021年11月24日
     * @serverComment
     *			根据条码获得商品信息
     * @return 查找到的对应的商品对象
     */
    @Override
    public EptGoodsVo findGoodsByBarcode(String barCode) {
        return this.getBaseMapper().findGoodsByBarcode(barCode);
    }
}
