package com.vanvov.common.utils;

import com.vanvov.common.core.domain.Positioner;

/**
 * @description 定位器工具类
 * @author zsj
 * @date Oct 25, 2022 Tue 9:17
 * @remark Positioner类的配套工具类
 */

public class PositionerTool {

    /**
     * 获得定位器中指定序号的格子的（绘制）起点坐标
     *
     * @param positioner 定位器（九宫格）对象
     * @return int[] 存放坐标点值
     *  0: x值；1: y值
     * @remark 面向业务版（Positioner增加了属性focusAt）
     */
    public static int[] getStartPoint(Positioner positioner) {
        // 每个格子的宽度
        int iGridWidth = positioner.getW() / 3;
        // 每个格子的高度
        int iGridHeight = positioner.getH() / 3;

        // 定位器外围起点坐标（X轴）
        int iStart_X = positioner.getX();
        int iStart_Y = positioner.getY();

        // 选定格子的起点坐标（X轴）
        int iResult_X = iStart_X + ((positioner.getFocusAt() - 1) % 3) * iGridWidth;
        int iResult_Y = iStart_Y + ((positioner.getFocusAt() - 1) / 3) * iGridHeight;

        return new int[]{iResult_X, iResult_Y};
    }
}
