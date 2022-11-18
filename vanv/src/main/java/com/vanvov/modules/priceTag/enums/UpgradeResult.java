package com.vanvov.modules.priceTag.enums;

/**
 * @description: 价签升级结果的定义
 * @author: zsj
 * @create: 2022-11-17 15:30
 */

public enum UpgradeResult {
    /**
     * 升级成功
     */
    SUCCEED(0),

    /**
     * 升级失败
     */
    FAILED(1);

    private int val;

    public int getVal() {
        return val;
    }

    UpgradeResult(int val) {
        this.val = val;
    }
}
