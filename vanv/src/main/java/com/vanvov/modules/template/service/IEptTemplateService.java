package com.vanvov.modules.template.service;

import com.alibaba.fastjson.JSONObject;
import com.google.zxing.WriterException;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.template.vo.TagPhotoVo;

import java.io.IOException;
import java.util.List;

/**
 * 模板管理Service接口
 *
 * @author vanv
 * @date 2022-03-11
 */
public interface IEptTemplateService extends IServicePlus<EptTemplate> {

    /**
     * 查询列表
     */
    TableDataInfo<EptTemplateVo> queryPageList(EptTemplateQueryBo bo);
    /**
     * 查询列表
     */
    List<EptTemplateVo> queryList(EptTemplateQueryBo bo);

    /**
     * @author mds
     * @DateTime 2022年3月16日 上午11:06:07
     * @serverComment
     *			保存模板信息
     * @param bean
     * @return
     */
    boolean saveTemplate(EptTemplate bean);

    /**
     * @author mds
     * @DateTime 2022年3月16日 上午11:06:41
     * @serverComment
     *			更新模板信息
     * @param bo
     * @return
     */
    boolean updateTemplate(EptTemplateEditBo bo);

    /**
     * @author zsj
     * @DateTime 2022年9月13日 上午09:42:06
     * @serverComment
     *			预览模板（展示图片）
     * @param jsonTplMetaData 前端传来的（新绘）模板的元数据信息（宽度、高度等）
     * @return String
     *          图片的url字符串（返给前端）
     */
    String previewTemplate(JSONObject jsonTplMetaData) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException;

    /**
     * @author zsj
     * @DateTime 2022年9月21日 上午10:08:06
     * @serverComment
     *			产生、预览（多个）条形码（展示图片）
     * @param jsonBarCodesMetaData 前端传来的（新绘）条形码的元数据信息（文本、宽度、高度，前景色/背景色等）
     * @return String
     *          图片的url字符串（返给前端）
     */
    String previewBarCodes(JSONObject jsonBarCodesMetaData) throws IllegalAccessException, NoSuchFieldException, IOException;

    /**
     * @author zsj
     * @DateTime 2022年9月22日 上午8:43:46
     * @serverComment
     *			产生、预览（单一）条形码（展示图片）
     * @param jsonBarCodeMetaData 前端传来的（新绘）条形码的元数据信息（文本、宽度、高度，前景色/背景色等）
     * @return String
     *          图片的url字符串（返给前端）
     */
    String previewBarCode(JSONObject jsonBarCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException;

    /**
     * @author zsj
     * @DateTime 2022年9月22日 下午12:06:35
     * @serverComment
     *			产生、预览（单一）二维码（展示图片）
     * @param jsonQrCodeMetaData 前端传来的（新绘）二维码的元数据信息（文本、宽度、高度，前景色/背景色等）
     * @return String
     *          图片的url字符串（返给前端）
     */
    String previewQrCode(JSONObject jsonQrCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException;

    /**
     * @author zsj
     * @DateTime 2022年9月23日 上午11:56:35
     * @serverComment
     *			取字典值
     * @param jsonTplMetaData 前端传来的json信息
     * @return String[]
     *          对应的字典值数组，0：分辨率的标识值；1：颜色的标识值
     */
    String[] getDictValueByTypeLabel(JSONObject jsonTplMetaData);

    /**
     * @author zsj
     * 根据模板标识获取与其关联的所有价签的图片对象VO的列表
     * @param templateId 模板id
     * @return TagPhotoVo对象列表
     * @remark Oct 02, 2022 Sun 17:16
     */
    List<TagPhotoVo> getTagPricePhotos(Long templateId);
}
