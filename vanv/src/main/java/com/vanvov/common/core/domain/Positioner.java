package com.vanvov.common.core.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description 定位器（九宫格）类定义
 * @author zsj
 * @date Oct 25, 2022 Tue 8:53
 * @remark 准备业务需求：点击九宫格的某一区位，在画布上相对应的位置绘制文本
 *  九宫格是3x3的阵列（矩阵），参照坐标系位于左上角，横向：向右递增；纵向：向下递增
 */

@Data //只提供默认（无参）构造器
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("九宫格定位对象")
public class Positioner implements Serializable {
    private static final long serialVersionUID = -4914691936472182424L;

    @ApiModelProperty("绘制起始坐标-X")
    @NotNull(message = "起始坐标点（横向值）不能为空")
    private Integer x;

    @ApiModelProperty("绘制起始坐标-Y")
    @NotNull(message = "起始坐标点（纵向值）不能为空")
    private Integer y;

    @ApiModelProperty("绘制宽度（外围）")
    @NotNull(message = "绘制总宽度不能为空")
    private Integer w;

    @ApiModelProperty("绘制高度（外围）")
    @NotNull(message = "绘制总高度不能为空")
    private Integer h;

    @ApiModelProperty("选定位置的序号")
    @NotNull(message = "选定的格子的序号不能为空")
    private Integer focusAt;
}
