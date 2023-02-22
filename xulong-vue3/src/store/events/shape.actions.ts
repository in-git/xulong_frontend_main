import { IShapeProps } from '@/interface/shape/IShape';
import { shapeList } from '../shapes'
import { unredo } from '../undo.redo';

/**
 * todo: 根据ID删除一个图形
 *
 * */
export const deleteShapeById = (id: string) => {
    shapeList.value = shapeList.value.filter(item => {
        return item.id !== id
    })
    unredo.save()
}

export const addShape = (item: IShapeProps) => {
    shapeList.value.push(item)
    unredo.save()
}

/* 更新组件的状态 */
export const updateShape = (item: IShapeProps) => {
    shapeList.value = shapeList.value.filter(e => {
        if (e.id === item.id) {
            e = item
        }
        return e
    })
    unredo.save()
}

/* 隐藏图形 */
export const toggleById = (id: string) => {
    var shape = getById(id)
    if (!shape) return
    shape.show = !shape.show
}

/**
 * todo:
 *
 * */
const getById = (id: string): IShapeProps | undefined => {
    return shapeList.value.find(e => {
        if (e.id === id) {
            return e
        }
    })
}