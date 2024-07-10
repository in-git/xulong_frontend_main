package com.vanvov.modules.goods.field.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.mapper.EptGoodsFieldMapper;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 商品字段业务层处理
 * @date 2022-12-23
 */
@Service
public class EptGoodsFieldServiceImpl extends ServiceImpl<EptGoodsFieldMapper, EptGoodsField> implements IEptGoodsFieldService {
    /**
     * 商品字段 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptGoodsFieldVo> mListPage(EptGoodsFieldVo vo) {
        IPage<EptGoodsFieldVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsFieldVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsFieldVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptGoodsFieldVo> mList(EptGoodsFieldVo vo) {
        if (vo == null) new EptGoodsFieldVo();
        List<EptGoodsFieldVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 查询字段
     *
     * @param deptId 门店ID
     */
    @Override
    public List<EptGoodsField> fieldsList(Long deptId, String del) {
        List<EptGoodsField> fields = lambdaQuery().eq(EptGoodsField::getStatus, "0").eq(del != null, EptGoodsField::getIsDel, del).and(wr -> wr.eq(EptGoodsField::getDeptId, deptId).or().isNull(EptGoodsField::getDeptId)).list();
        return fields.stream().filter(t -> StringUtils.isNotBlank(t.getFieldName())).filter(t -> StringUtils.isNotBlank(t.getFieldCode())).collect(Collectors.toList());
    }

    /**
     * @param deptId 门店ID
     */
    @Override
    public String genFieldCode(Long deptId) {
        String code;
        boolean make;
        do {
            code = RandomStringUtils.randomAlphabetic(5);
            make = lambdaQuery().eq(EptGoodsField::getDeptId, deptId).eq(EptGoodsField::getFieldCode, code).count() > 0;
        } while (make);

        return code;
    }

    @Override
    public <T> T goodsFieldList(Long deptId, List<JSONObject> jsonObjects, BiFunction<StringBuilder, List<KvObject<String, String>>, T> func) {
        if (jsonObjects == null || jsonObjects.isEmpty()) return func.apply(new StringBuilder(), new ArrayList<>());
        // 转换
        List<KvObject<String, String>> objects = jsonObjects.stream().map(t -> new KvObject<>(t.getString("id"), t.getString("name"))).collect(Collectors.toList());

        // 错误消息
        StringBuilder uBuilder = new StringBuilder();
        StringBuilder iBuilder = new StringBuilder();
        List<KvObject<String, String>> success = new ArrayList<>();

        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptGoodsField::getFieldCode).eq(EptGoodsField::getDeptId, deptId);
        List<EptGoodsField> fields = baseMapper.selectList(wrapper);
        fields = fields == null ? new ArrayList<>() : fields;
        // 当前已存在的字段
        Set<String> strings = fields.stream().map(EptGoodsField::getFieldCode).collect(Collectors.toSet());
        // 修改/新增
        Map<String, List<KvObject<String, String>>> groups = objects.stream().collect(Collectors.groupingBy(t -> strings.contains(t.getId()) ? "UPDATE" : "CREATE"));
        List<KvObject<String, String>> UPDATE = groups.getOrDefault("UPDATE", new ArrayList<>());

        if (!UPDATE.isEmpty()) {
            for (KvObject<String, String> object : UPDATE) {
                LambdaUpdateWrapper<EptGoodsField> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(EptGoodsField::getFieldName, object.getName()).eq(EptGoodsField::getFieldCode, object.getId()).eq(EptGoodsField::getDeptId, deptId);
                if (baseMapper.update(updateWrapper) == 0) {
                    uBuilder.append(object.getName()).append(",");
                } else {
                    success.add(object);
                }
            }
        }

        List<KvObject<String, String>> CREATE = groups.getOrDefault("CREATE", new ArrayList<>());
        if (!CREATE.isEmpty()) {
            for (KvObject<String, String> object : CREATE) {
                EptGoodsField field = new EptGoodsField();
                field.setFieldCode(object.getId());
                field.setFieldName(object.getName());
                field.setDeptId(deptId);

                if (baseMapper.insert(field) == 0) {
                    iBuilder.append(object.getName()).append(",");
                } else {
                    success.add(object);
                }
            }
        }

        StringBuilder builder = new StringBuilder();
        if (uBuilder.length() > 0) {
            builder.append("UPDATE ERROR:[").append(uBuilder.substring(0, uBuilder.length() - 1)).append("]");
        }
        if (iBuilder.length() > 0) {
            builder.append("INSERT ERROR:[").append(iBuilder.substring(0, iBuilder.length() - 1)).append("]");
        }
        return func.apply(builder, success);
    }
}
