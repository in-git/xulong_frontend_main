package com.vanvov.modules.priceTag.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zsj
 * @description 价签升级下发包对象
 * @date Nov 17, 2022 Thu 15:11
 * @remark 用于升级指令下发
 */

@Data
public class EptUpgradeInfo implements Serializable {
    private static final long serialVersionUID = 5038317262865413151L;

    private String action = "eptUpgrade";
    private String stationNum;
    private String fwCode; //返回设备端（用以判断是否有必要再行下载固件文件-大量价签的时候，此举有意义）
    private String binUrl;
    private List<EptUpgradeVo> tags;
}
