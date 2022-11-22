package com.vanvov.modules.priceTag.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zsj
 * @description 价签升级对象
 * @date Nov 17, 2022 Thu 15:02
 * @remark 用于升级价签固件指令的下发
 */

@Data
public class EptUpgradeVo implements Serializable {
    private static final long serialVersionUID = -4145412175958856732L;

    private String tagCode;
}
