export enum ShapeTypeEnum {
    rect = "rect"
}

export type handlesType = 'tl' | 'tm' | 'tr' | 'ml' | 'mr' | 'bl' | 'bm' | 'br'
export interface IShapeProps {
    type: ShapeTypeEnum,
    title: string,
    id: string,
    w: number,
    h: number,
    x: number,
    y: number,

    /* 初始化高度 */
    initH: number,
    /* 初始宽度 */
    initW: number,
    /* 最小宽度 */
    minW: number,
    /* 最小宽度 */
    minH: number,
    /* 是否为激活状态 */
    active: boolean,
    /* 是否允许拖拽 */
    draggable: boolean,
    /* 是否锁定大小 */
    lockAspectRatio: boolean,
    /* 是否允许调整大小 */
    resizable: boolean,
    /* 禁止在x轴上移动 */
    disabledX: boolean,
    /* 禁止在y轴上移动 */
    disabledY: boolean,
    /* 禁止修改宽度 */
    disabledW: boolean,
    /* 禁止修改高度 */
    disabledH: boolean,
    /* 是否允许拖出框外 */
    parent: boolean,
    /* 控制手柄 */
    handles: Array<handlesType>,
    /* 组件类名，相当于class='**' */
    classNameDraggable: string,
    /* 在调整大小时，显示该样式 */
    classNameResizable: string,
    /* 在拖拽时，显示该样式 */
    classNameDragging: string,
    /* 组件在活跃的时候显示的类 */
    classNameActive: string,
    /* 缩放时手柄显示的类 */
    classNameHandle: string,
    /* 调整大小中显示的类 */
    classNameResizing: string,

    [key: string]: any


}
/**
 * todo: 事件
 *
 * */
export interface IShapeEvent {
    /* 激活触发 */
    activated: Function,
    /* 失去焦点触发 */
    deactivated: Function,
    /* 拖拽开始时触发 */
    dragStart: Function,
    /* 拖拽过程中时触发 */
    dragging: Function,
    /* 拖拽结束时触发 */
    dragEnd: Function,
    /* 调整大小开始时触发 */
    resizeStart: Function,
    /* 调整大小结束时触发 */
    resizeEnd: Function,
}