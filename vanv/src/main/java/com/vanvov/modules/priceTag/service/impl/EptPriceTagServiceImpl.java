package com.vanvov.modules.priceTag.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.TopicConstants;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.common.utils.StringUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.ImageBackendingUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.priceTag.vo.EptUpgradeInfo;
import com.vanvov.modules.priceTag.vo.EptUpgradeVo;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.service.impl.RegionComparator;
import com.vanvov.modules.template.vo.TagPhotoVo;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.*;

/**
 * 价签管理Service业务层处理
 *
 * @author vanv
 * @date 2021-10-12
 */

@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {

    @Autowired
    private IEptSendQueueService iEptSendQueueService;
    @Autowired
    private ServerConfig serverConfig;

    @Autowired
    private IEptTemplateService iEptTemplateService;
    @Autowired
    private IEptGoodsService iEptGoodsService;
    @Autowired
    private IEptGoodsFieldService iEptGoodsFieldService;
    @Autowired
    private IEptGoodsExpandService iEptGoodsExpandService;
    @Autowired
    private MqttService mqttService;

    @Autowired
    private IEptPriceTagService iEptPriceTagService;
    @Autowired
    private IEptStationService iEptStationService;

    ///private IEptPriceTagService iEptPriceTagService;
    ///private IEptResolutionService iEptResolutionService;

    private static final String PREVIEW_IMAGE_FORMAT = "bmp";
    ///private static final int DEFAULT_ROTATE_DEGREE = -90; //逆时针90度（单位：角度）

    @Override
    public TableDataInfo<EptPriceTagVo> queryPageList(EptPriceTagQueryBo bo) {
        Page<EptPriceTagVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptPriceTagVo> queryList(EptPriceTagQueryBo bo) {
        Page<EptPriceTagVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public boolean verifyTagCode(Long tagId, String tagCode) {
        // TODO Auto-generated method stub
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getTagCode, tagCode);
        wrapper.ne((tagId != null && tagId > 0), EptPriceTag::getTagId, tagId);
        Integer count = baseMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public String importTags(List<EptPriceTagImportVo> tagsList, boolean updateSupport, String operName) {
        // TODO Auto-generated method stub
        if (CollUtil.isEmpty(tagsList)) {
            throw new CustomException("导入价签数据不能为空！");
        }
        int rowNum = 1;
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptPriceTagImportVo tag : tagsList) {
            ++rowNum;
            if (tag == null || StrUtil.isBlank(tag.getTagCode()) || StrUtil.isBlank(tag.getTagColor()) || tag.getTagResolution() == null) {
                throw new CustomException("导入失败<br/>第" + rowNum + "行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            try {
                // 验证是否存在这个商品
                LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptPriceTag::getTagCode, tag.getTagCode());
                EptPriceTag eptPriceTag = baseMapper.selectOne(wrapper);
                if (Validator.isNull(eptPriceTag)) {
                    EptPriceTag ptag = BeanUtil.toBean(tag, EptPriceTag.class);
                    ptag.setCreateBy(operName);
                    baseMapper.insert(ptag);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、价签 " + tag.getTagCode() + " 导入成功");
                } else if (updateSupport) {
                    EptPriceTag ptag = BeanUtil.toBean(tag, EptPriceTag.class);
                    ptag.setUpdateBy(operName);
                    ptag.setTagId(ptag.getTagId());
                    baseMapper.updateById(ptag);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、价签 " + tag.getTagCode() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、价签 " + tag.getTagCode() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、价签 " + tag.getTagCode() + " 导入失败：";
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
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePriceTag(EptPriceTagEditBo bo, boolean toSendQueue) {
        ///System.out.println("------update price");
        /// TODO Auto-generated method stub
        EptPriceTag update = BeanUtil.toBean(bo, EptPriceTag.class);

        // 操作[保存&下发]时才修改价签图片信息-而修改价签自身信息（【价签管理】模块）时不会/不应进入下面控制逻辑
        if (bo.getGoodsId() != null) { //原为.isBindGoods()
            update.setBindingTime(new Date());
            //处理图片
            // 上传文件路径
            String filePath = VanvConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName;

            try {
                String host = serverConfig.getUrlInIP(); //原为："http://169.254.109.254:9020/epts-api";
                fileName = FileUploadUtils.uploadBase64(filePath, bo.getTagPhoto(), host, bo.getTagId());

                ///System.out.println(serverConfig.getUrl());
                if (StrUtil.isNotEmpty(fileName)) { //Nov 02, 2022 Wed 10:04：isNotBlank->...
                    update.setTagPhoto(fileName);
                }
            } catch (IOException e) {
                /// TODO Auto-generated catch block
                throw new CustomException(e.getMessage(), e);
            }

            if (toSendQueue) { ///Nov 14, 2022 Mon 18:05
                iEptSendQueueService.saveSendQueue(update); //On Nov 07, 2022 Mon 11:30
            } ///Nov 14, 2022 Mon 18:05
        }

        boolean bool = this.updateById(update);

//        iEptSendQueueService.saveSendQueue(update.getTagId(), update.getGoodsId()); //自测时，可以暂时先屏蔽

        return bool;
    }

    @Override
    public boolean updatePriceTagPhoto(List<TagPhotoVo> tagPhotos) {
        // TODO Auto-generated method stub
        if (CollUtil.isNotEmpty(tagPhotos)) {
            String filePath = VanvConfig.getUploadPath();

            for (TagPhotoVo vo : tagPhotos) {
                // 上传并返回新文件名称
                String fileName;

                try {
                    fileName = FileUploadUtils.uploadBase64(filePath, vo.getTagPhoto(), serverConfig.getUrlInIP(), vo.getTagId()); //原为：serverConfig.getUrl()

                    if (StrUtil.isNotEmpty(fileName)) { //Nov 02, 2022 Wed 10:04：isNotBlank->...
                        this.lambdaUpdate().set(EptPriceTag::getTagPhoto, fileName).eq(EptPriceTag::getTagId, vo.getTagId()).update();
//                        iEptSendQueueService.saveSendQueue(vo.getTagId(), vo.getGoodsId()); //自测时，可以暂时先屏蔽
                        vo.setTagPhoto(fileName); //On Nov 07, 2022 Mon 11:31
                    }
                } catch (IOException e) {
                    throw new CustomException(e.getMessage(), e);
                }
            }

            iEptSendQueueService.saveSendQueue(tagPhotos); //On Nov 07, 2022 Mon 11:32
        }

        return true;
    }

    /**
     * 价签模块-绑定模板和商品形成价签实例
     *
     * @param tplId    模板标识
     * @param goodsId  商品标识
     * @param toRotate 价签图片是否需要旋转
     * @param degree   价签图片旋转的度数（单位：角度）
     * @return 图片的url和图片的Base64串表示（返给前端显示使用和后续传递给【保存&下发】功能）
     * 0: 整张（彩色）图片的url；1:已拆分为两个图片的Base64串表示（Data URI格式，以#号连接）
     * @throws IOException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws WriterException
     * @author zsj
     * @remark Oct 02, 2022 Sun 21:35
     * 目前，由【批量更新】调用此方法
     * 接下来，可以【保存&下发】到价签（物理）设备
     * 注意：此方法暂时仅在【批量更新】时有效调用
     */
    @Override
    public String[] bindTplAndGoods(Long tplId, Long goodsId, boolean toRotate, int degree) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException {
        String[] strArrayReturn = null;

        // 生成写入图片文件的路径及其url
        String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

        EptTemplate template = iEptTemplateService.getById(tplId);

        // 若图片待保存的路径生成失败或者收到的模板标识不是有效的，则直接返回null
        if (strArrayPrepared == null || template == null) {
            return strArrayReturn;
        }

        strArrayPrepared[1] = serverConfig.getUrlInIP() + strArrayPrepared[1];

        EptGoods goods = iEptGoodsService.getById(goodsId);

        String strMetaDataOrPreview; //用以存放此模板（定义）的元数据或者（用于预览的）Base64串（Data URI格式）

        // 若提供了（欲绑定的）商品（标识），则获取模板中需要的商品属性并填充对应位置的动态文本，生成图片，返回其url和Base64串
        if (goods != null) {
            ///boolean bToRotate;

            /// 相同模板+相同商品，可能对应不同的价签尺寸和/或价签颜色，所以下面可能返回多条记录！
            ///EptPriceTag priceTag = iEptPriceTagService.getBaseMapper().selectOne(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, tplId).eq(EptPriceTag::getGoodsId, goodsId));
            ///EptResolution resolution = iEptResolutionService.getBaseMapper().selectOne(new LambdaQueryWrapper<EptResolution>().eq(EptResolution::getResolutionId, priceTag.getTagResolution()));

            ///bToRotate = (resolution.getToRotate() == 1);

            strMetaDataOrPreview = template.getTemplateData(); //取得此模板的元数据（定义信息）

            JSONObject jsonTplMetaData = JSONObject.parseObject(strMetaDataOrPreview);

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

                        ///try {
                        ///regionLocal.setText(getterMethod.invoke(goods).toString()); //动态文本的占位被实际商品信息替换
                        regionLocal.setText(StringUtils.textReplacing(regionLocal.getText(), strText)); //动态文本的占位被实际商品信息替换（Nov 08, 2022 Tue: "123{{ABC}}456" -> "123xyz456"）
                        ///} catch (InvocationTargetException e) {
                        ///e.printStackTrace(System.err);
                        ///}
                    } catch (/*NoSuchMethodException | */InvocationTargetException e) {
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
                image = (BufferedImage) ImgUtil.rotate(image, degree);
            }

            ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));

            strArrayReturn = new String[]{strArrayPrepared[1], ImageBackendingUtils.getBase64OfBufferedImage(image, PREVIEW_IMAGE_FORMAT)};
        } else {
            strMetaDataOrPreview = template.getPreview();
            BufferedImage bufImage = ImgUtil.toImage(strMetaDataOrPreview.substring(strMetaDataOrPreview.indexOf(',') + 1));
            ImageIO.write(bufImage, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));

            strArrayReturn = new String[]{strArrayPrepared[1], ImageBackendingUtils.getBase64OfBufferedImage(bufImage, PREVIEW_IMAGE_FORMAT)};
        }

        return strArrayReturn;
    }

    /**
     * 价签模块-绑定模板和商品形成价签实例
     *
     * @param tplId   模板标识
     * @param goodsId 商品标识
     * @return 图片的url
     * @throws IOException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws WriterException
     * @author zsj
     * @remark Oct 09, 2022 Sun 16:34
     * 后续操作：【保存&下发】到价签（物理）设备
     */
    @Override
    public String clickTplPreviewWithGoods(Long tplId, Long goodsId) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException {
        String strReturn = null;

        // 生成写入图片文件的路径及其url
        String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

        EptTemplate template = iEptTemplateService.getById(tplId);

        // 若图片待保存的路径生成失败或者收到的不是有效的模板，则直接返回null
        if (strArrayPrepared == null || template == null) {
            return strReturn;
        } else {
            strReturn = strArrayPrepared[1]; //待返回（下面将生成的）图片url
        }

        EptGoods goods = iEptGoodsService.getById(goodsId);

        String strMetaDataOrPreview; //用以存放此模板（定义）的元数据或者（用于预览的）Base64串（Data URI格式）

        // 对所提供的（绑定）商品，获取模板中其各项属性并填充对应位置的动态文本，生成图片
        if (goods != null) {
            strMetaDataOrPreview = template.getTemplateData(); //取得此模板的元数据（定义信息）

            JSONObject jsonTplMetaData = JSONObject.parseObject(strMetaDataOrPreview);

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
                    // 获取此商品所需（动态展示）的属性信息，动态设置为待绘画的文本
                    try {
                        String strAttriName = regionLocal.getFieldCode();
                        String strFirstLetter = strAttriName.split("")[0];
                        String strMethodName = "get" + strAttriName.replaceFirst(strFirstLetter, strFirstLetter.toUpperCase());

                        String strText = "";

                        Method goodsMethod = ReflectUtil.getMethodByName(EptGoods.class, true, strMethodName);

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

                        regionLocal.setText(StringUtils.textReplacing(regionLocal.getText(), strText)); //动态文本的占位被实际商品信息替换（Nov 08, 2022 Tue: "123{{ABC}}456" -> "123xyz456"）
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
                    if (strShapeType.equalsIgnoreCase("d-qrcode")) { //若是动态二维码，则填充region的text属性为给定商品的“二维码URL”字段信息（有可能为空，若不处理后面绘制二维码将出错！）
                        regionLocal.setText(StrUtil.emptyToDefault(goods.getQrcodeUrl().trim(), "http://www.xl-scan.cn/"));
                    }

                    image = ImageBackendingUtils.qrcodeDraw(image, regionLocal);
                }
            }

            ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));
        } else {
            strMetaDataOrPreview = template.getPreview();
            BufferedImage bufImage = ImgUtil.toImage(strMetaDataOrPreview.substring(strMetaDataOrPreview.indexOf(',') + 1));
            ImageIO.write(bufImage, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));
        }

        return strReturn;
    }

    /**
     * 统计指定模板下绑定了多少个价签
     *
     * @param tplId 模板标识
     * @return 指定模板下绑定的价签的数量
     * @author zsj
     * @reamark Oct 03, 2022 Mon 16:27
     */
    @Override
    public Long countPriceTagByTplId(Long tplId) {
        return this.baseMapper.selectCount(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, tplId)).longValue();
    }

    /**
     * 处理升级价签固件请求
     *
     * @param fwCode   升级到的版本号（例如，v2211170001）
     * @param tagCodes 待升级的价签的编码（数组）
     * @return 操作结果（true：成功；false：失败）
     * @author zsj
     * @datetime Nov 17，2022 Thu 16:11
     */
    @Override
    public boolean priceTagUpgrade(String fwCode, String[] tagCodes, boolean upgradeAll) {

        // 生成升级文件的url...

        String strUpgradeFilePath = String.format("%s/%s.%s", VanvConfig.getUpgradePath(), fwCode, "bin"); //例如：/home/soft/springboot/epts/uploadPath/upgrade/v2211170001.bin

        // 判断请求的升级文件是否存在
        if (!new File(strUpgradeFilePath).exists()) {
            return false;
        }

        int iLastUploadPathIndex = VanvConfig.getProfile().length() + 1; //相当于："/home/soft/springboot/epts/uploadPath/".length()
        String strLastUploadPathName = StrUtil.subSuf(VanvConfig.getUpgradePath(), iLastUploadPathIndex); //亦即：upgrade
        String strFileNameRet = String.format("%s/%s/%s.%s", Constants.RESOURCE_PREFIX, strLastUploadPathName, fwCode, "bin"); //例如，/profile/upgrade/v2211170001.bin

        String strBinURL = serverConfig.getUrlInIP() + strFileNameRet; //例如，http://192.168.0.121:9020/epts-api/profile/upgrade/v2211170001.bin

        // 生成并下发数据包......

        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        Map<String, List<EptUpgradeVo>> map = new HashMap<>();

        if (upgradeAll) {
            queryWrapper.select("station_id");
            List<EptPriceTag> lstAllPriceTag = iEptPriceTagService.list(queryWrapper);

            for (EptPriceTag eptLocal : lstAllPriceTag) {
                EptStation station = iEptStationService.getById(eptLocal.getStationId());

                this.appendPriceTagByStation(map, station.getStationNum(), eptLocal.getTagCode());
            }
        } else {
            for (String tagCodeLocal : tagCodes) {
                queryWrapper.eq("tag_code", tagCodeLocal);

                EptPriceTag priceTag = iEptPriceTagService.getOne(queryWrapper);

                if (priceTag != null) {
                    EptStation station = iEptStationService.getById(priceTag.getStationId());

                    this.appendPriceTagByStation(map, station.getStationNum(), tagCodeLocal);
                }

                queryWrapper.clear();
            }
        }

        for (String stationNum : map.keySet()) {
            EptUpgradeInfo upgradeInfo = new EptUpgradeInfo();
            upgradeInfo.setStationNum(stationNum);
            upgradeInfo.setFwCode(fwCode);
            upgradeInfo.setBinUrl(strBinURL);
            upgradeInfo.setTags(map.get(stationNum));

            mqttService.send(TopicConstants.getEPTUpgradeTopicByStationNum(stationNum), JSON.toJSONString(upgradeInfo));
        }

        return true;
    }

    /**
     * 组成待更新固件版本的价签的列表（以不同的所属基站进行映射）
     *
     * @param map        映射容器对象
     * @param stationNum 基站编码
     * @param tagCode    价签编码
     * @author zsj
     * @remark 辅助方法
     */
    private void appendPriceTagByStation(Map<String, List<EptUpgradeVo>> map, String stationNum, String tagCode) {
        EptUpgradeVo upgradeVo = new EptUpgradeVo();
        upgradeVo.setTagCode(tagCode);

        if (map.containsKey(stationNum)) {
            List<EptUpgradeVo> lstMapValue = map.get(stationNum);
            lstMapValue.add(upgradeVo);
            map.replace(stationNum, lstMapValue);
        } else {
            List<EptUpgradeVo> lstUpgradeVo = new ArrayList<>();
            lstUpgradeVo.add(upgradeVo);

            map.put(stationNum, lstUpgradeVo);
        }
    }
}
