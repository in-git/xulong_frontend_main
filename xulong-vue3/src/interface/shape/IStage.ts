/**
 * todo: 价签属性
 *
 * */
/* 设备属性颜色 */
export enum IDeviceColor {
    BW = "黑白",
    BWR = "黑白红",
    WR = "白红",
}
/* 颜色合集 */
export enum IColor {
    WHITE = "white",
    BLUE = "blue",
    RED = "red",
}
export interface IStage {
    /* 价签的宽度 */
    w: number,
    /* 价签的高度 */
    h: number,
    /* 模板ID */
    id: string,
    /* 背景颜色 */
    backgroundColor: IColor,
    /* 放大倍数 */
    scale: number,
    /* 吸附效果 */
    isAdsorption: boolean,
    /* 是否和父组件对齐 */
    adsorbParent: boolean,
    /* 自定义校准线-列，元素拖动到这里会发生吸附 */
    adsorbCols: Array<number>,
    /* 自定义校准线-行 */
    adsorbRows: Array<number>,
    /* 是否显示实时参考线 */
    referenceLineVisible: boolean,
    /* 实时参考线的颜色 */
    referenceLineColor: string,
    /* 画布旋转 */
    rotate: number,
    draggable:boolean,
    /* 显示标尺 */
    showRule:boolean,
}