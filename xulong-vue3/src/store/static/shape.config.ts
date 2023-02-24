import { IColor, IType } from '@/interface/shape/IStage';
import { IShapeNavConfigProps, IShapeProps, ShapeTypeEnum } from '../../interface/shape/IShape';
/**
 * todo:获取属性
 *
 * */



/* 通用属性 */
export const shapeProps: IShapeProps = {
    x: 10,
    y: 10,
    w: 40,
    h: 40,
    show: true,
    disableUserSelect: true,
    preventDeactivation: false,
    lock: false,
    axis: "both",
    grid: [1, 1],
    id: "",
    z: 0,
    minWidth: 1,
    minHeight: 1,
    active: true,
    draggable: true,
    lockAspectRatio: false,
    resizable: true,
    parent: true,

    handles: [],
    classNameDraggable: '',
    classNameResizable: '',
    classNameDragging: '',
    classNameActive: '',
    classNameHandle: '',
    classNameResizing: '',
}

/* 矩形的专属属性 */
export type RectType = {
    backgroundColor: IColor,
    type: IType
}

/* 需要通过方法将其居中显示 */
export let rectConfig: IShapeProps & RectType = {
    backgroundColor: IColor.WHITE,
    type: IType.RECT,
    ...shapeProps,
}

/**
 * todo: 文本专有属性
 *
 * */
export type TextType = {
    text: string,
    backgroundColor: IColor,
    /* 字体大小 */
    fontSize: number,
    /* 字体颜色 */
    fontColor: IColor,
    /* 是否可编辑，初始化为true,方便用户输入 */
    edit: boolean,
    /* 行高 */
    lineHeight: number,
    /* 超出隐藏 */
    overflow: boolean,
    wrap: boolean
}

export let textConfig: IShapeProps & TextType = {
    text: "",
    backgroundColor: IColor.WHITE,
    type: IType.TEXT,
    fontSize: 12,
    fontColor: IColor.BLACK,
    edit: true,
    lineHeight: 14,
    overflow: false,
    /* 公共属性 */
    ...shapeProps,
    wrap: false
}


