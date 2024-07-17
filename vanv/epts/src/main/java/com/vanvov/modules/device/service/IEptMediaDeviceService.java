package com.vanvov.modules.device.service;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.domain.ObjectMeta;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.vo.EptBoundThemeVo;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import org.jetbrains.annotations.NotNull;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @author vanv
 * @version 1.0
 * @description LCD设备业务层接口
 * @date 2024-03-01
 */
public interface IEptMediaDeviceService extends ICommonService<EptMediaDevice, EptMediaDeviceVo> {
    /**
     * 根据价编号查询详情
     */
    EptMediaDeviceVo getInfoByCode(HttpServletRequest request, String tagCode);

    /**
     * 批量板绑定模版下载
     */
    void boundTemplate(HttpServletRequest request, HttpServletResponse resp);

    /**
     * 绑定与下发
     *
     * @param vo 操作的设备
     */
    void bound(EptMediaDeviceVo vo);


    /**
     * 预览
     *
     * @param theme 主题
     */
    String render(EptThemeTemplate theme);

    /**
     * 广告投放
     *
     * @param metaList 投放内容
     * @param type     目标类型
     * @param objects  查询索引
     */
    void publicize(@NotNull String name, int width, int height, List<ObjectMeta> metaList, String type, Set<String> objects);

    /**
     * @param theme   主题
     * @param devices 设备
     */
    void render(EptThemeTemplate theme, ModuleConfigure configure, EptMediaDevice... devices);

    /**
     * 绑定
     *
     * @param vo 操作的设备
     */
    void bound(EptBoundThemeVo vo);

    /**
     * 解除绑定
     *
     * @param vo 设备
     */
    void unbound(EptMediaDeviceVo vo);

    /**
     * @param to           转入门店
     * @param serializable 转入标签
     */
    int refModify(Long to, String[] serializable);

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    int refModify(Long from, Long to);

    /**
     * @param serializable 转入设备
     */
    int recover(String[] serializable);

    /**
     * @param from 转出门店ID
     */
    int recover(Long from);

    /**
     * 批量绑定设备
     *
     * @param bytes 绑定关系表
     */
    int refDevices(byte[] bytes);

    /**
     * 入库
     *
     * @param bytes 字节流
     */
    Object warehouse(byte[] bytes, LoginUser user);

    /**
     * 转移
     *
     * @param bytes 字节流
     */
    Object shift(byte[] bytes, LoginUser user);


    /**
     * 多商品映射
     *
     * @param deptId 当前门店ID
     * @param list   当前设备列表
     * @param comma  显示逗号
     */
    List<EptMediaDeviceVo> refResultMap(Long deptId, List<EptMediaDeviceVo> list, boolean comma);

    /**
     * 多商品映射
     *
     * @param deptId 当前门店ID
     * @param list   当前设备列表
     */
    List<EptMediaDeviceVo> refResultMap(Long deptId, List<EptMediaDeviceVo> list);

    /**
     * * @param id      设备编号
     * * @param nLast   数据版本标识
     * * @param version 版本号
     * * @param data    数据
     */
    void newLcdUpdate(String id, Integer nLast, String version, JSONObject data);

    /**
     * @param id      设备编号
     * @param nLast   数据版本标识
     * @param version 版本号
     * @param data    数据
     */
    void lcdUpdate(String id, Integer nLast, String version, JSONObject data, Consumer<Integer> func);

    /**
     * 设备分组名集合
     *
     * @param deptId 门店ID
     */
    List<Map<String, String>> options(Long deptId);

    /**
     * 设备批量分组
     *
     * @param deptId   门店ID]
     * @param label    组名
     * @param mediaIds 设备ID
     */
    int labels(Long deptId, String label, List<String> mediaIds);

    /**
     * 自动分组
     *
     * @param deptId 门店ID
     */
    void autoGroups(Long deptId);
}
