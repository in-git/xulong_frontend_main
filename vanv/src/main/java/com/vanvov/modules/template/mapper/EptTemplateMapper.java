package com.vanvov.modules.template.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.DictionaryVo;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.template.vo.TagPhotoVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 模板管理Mapper接口
 *
 * @author vanv
 * @date 2022-03-11
 */
public interface EptTemplateMapper extends BaseMapperPlus<EptTemplate> {

    Page<EptTemplateVo> listPage(Page<EptTemplateVo> page, @Param(Constants.QB) EptTemplateQueryBo bo);

    /**
     * 根据类型标签获取类型值
     *
     * @author zsj
     * @param dictType 字典类型
     * @param labels   标签之值（数组）
     * @return 对应的字典值
     * @remark Sep 23, 2022 Fri 11:41
     */
    String getDictValueByTypeLabel(@Param("dictType") String dictType, @Param("array") String[] labels);

    /**
     * 根据类型标签获取类型值
     *
     * @author zsj
     * @param dictType 字典类型
     * @param values   标签之值（数组）
     * @param getLabelByValue 是否是根据字典值返回标签信息
     * @return 字典对象
     * @remark Sep 23, 2022 Fri 14:01
     */
    DictionaryVo getDictVoByMapping(@Param("dictType") String dictType, @Param("array") String[] values, @Param("isGetLabelByValue") boolean getLabelByValue);

    /**
     * @author zsj
     * 根据模板标识获取与其关联的所有价签的图片对象VO的列表
     * @param templateId 模板id
     * @return TagPhotoVo对象列表
     * @remark Oct 02, 2022 Sun 17:01
     */
    List<TagPhotoVo> getTagPricePhotos(@Param("tplId") Long templateId);
}
