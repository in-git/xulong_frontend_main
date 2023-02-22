import { reactive, ref } from 'vue';
import { IColor } from '../interface/shape/IStage';
import { nanoid } from 'nanoid';
import { IShapeNavConfigProps, IShapeProps, ShapeTypeEnum } from '../interface/shape/IShape';
import { createRect } from './events/shape.create';
/**
 * todo:获取属性
 *
 * */

/* 导出用于创建导航的矩形图标 */
export const rectNavConfig: IShapeNavConfigProps = {
    icon: "square",
    title: '矩形',
    showIcon: false,
    backgroundColor: IColor.WHITE,
    type: ShapeTypeEnum.rect,
    hotkey: "CTRL + R",
    showSubItems: false,
    children: [
        {
            icon: "square",
            title: '矩形',
            showIcon: false,
            backgroundColor: IColor.WHITE,
            type: ShapeTypeEnum.rect,
            hotkey: "CTRL + R",
            event() {
                createRect()
            }
        },
    ]
}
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
    id: nanoid(),
    z: 0,
    minWidth: 0,
    minHeight: 0,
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
/* 需要通过方法将其居中显示 */
export let rectConfig: IShapeProps & IShapeNavConfigProps = {
    ...shapeProps,
    ...rectNavConfig
}



/* 导出所有图形的导航,底部工具栏 */
export const allShapeNav = reactive([
    rectNavConfig
])