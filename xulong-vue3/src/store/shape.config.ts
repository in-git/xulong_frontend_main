import { nanoid } from 'nanoid';
import { IShapeProps, ShapeTypeEnum } from './../interface/IShape';
/**
 * todo:获取属性
 *
 * */
/* 需要通过方法将其居中显示 */
export let rectConfig: IShapeProps = {
    x: 10,
    y: 10,
    w: 40,
    h: 40,
    icon: "square",
    type: ShapeTypeEnum.rect,
    disableUserSelect: true,
    preventDeactivation: true,
    title: '',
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
    showIcon: false,
    handles: [],
    classNameDraggable: '',
    classNameResizable: '',
    classNameDragging: '',
    classNameActive: '',
    classNameHandle: '',
    classNameResizing: ''
}
