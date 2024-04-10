package com.vanvov.modules.station.service;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.vo.EptStationVo;

import java.util.List;
import java.util.function.Consumer;

/**
 * @author vanv
 * @version 1.0
 * @description 基站业务层接口
 * @date 2022-12-23
 */
public interface IEptStationService extends ICommonService<EptStation, EptStationVo> {
    /**
     * 基站缓存
     */
    List<MQStationInfo> listNews();

    /**
     * @param num    基站编号
     * @param status 状态
     */
    void listen(String num, OnlineStatus status, Consumer<Boolean> func);

    /**
     * @param to           目标
     * @param serializable 数据
     */
    int refModify(Long to, Long[] serializable);

    /**
     * @param from 数据来源
     * @param to   目标
     */
    int refModify(Long from, Long to);

    /**
     * @param serializable 转入基站
     */
    int recover(Long[] serializable);

    /**
     * @param from 转出门店ID
     */
    int recover(Long from);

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
     * 初始化
     */
    void initMqttResp();

    /**
     * 基站上报
     */
    void mqttResp(String stationNum, Byte belong);

    /**
     * 删除基站
     */
    void removed(List<EptStation> stations);

    /**
     * 门店基站组网编码
     *
     * @param deptId 门店ID
     */
    void belongNetwork(Long deptId);

    /**
     * 使用新协议
     *
     * @param num 基站编号
     */
    boolean isNewProto(String num);

    /**
     * 组网缓存
     *
     * @param deptId 门店ID
     */
    void belongNetworkCache(Long deptId);
}