import { IShapeProps } from './../../interface/IShape';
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
export const updateShape = (item: IShapeProps) => {
    shapeList.value = shapeList.value.filter(e => {
        if (e.id === item.id) {
            e = item
        }
        return e
    })
    unredo.save()
}