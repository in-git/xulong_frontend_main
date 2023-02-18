import { currentShapeType } from './../store/shapes';
import { IShapeProps, ShapeTypeEnum } from './../interface/IShape';
import { IRect } from '@/interface/IRectangle';
import { IColor } from '@/interface/IStage';
/**
 * todo:获取属性
 *
 * */

export const getRectConfig = () => {
    if (!currentShapeType.value) return

    /* 根据不同类型获取不同属性 */
    let typeList = [
        {
            type: 'rect',
            value: rectConfig
        }
    ]
    return typeList.find(item => {
        if (item.type == currentShapeType.value) {
            return item
        }
    })
}
export let rectConfig: IRect = {
    type: ShapeTypeEnum.rect,
    title: '',
    id: '',
    w: 0,
    h: 0,
    x: 0,
    y: 0,
    initH: 0,
    initW: 0,
    minW: 0,
    minH: 0,
    active: false,
    draggable: true,
    lockAspectRatio: false,
    resizable: true,
    disabledX: false,
    disabledY: false,
    disabledW: false,
    disabledH: false,
    parent: true,
    handles: ['bl', 'bm', 'br', 'ml', 'mr', 'tl', 'tm', 'tr'],
    classNameDraggable: '',
    classNameResizable: '',
    classNameDragging: '',
    classNameActive: '',
    classNameHandle: '',
    classNameResizing: '',
    backgroundColor: IColor.WHITE,
    hasBorder: false,
}
