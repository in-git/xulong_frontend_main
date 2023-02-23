import { nanoid } from 'nanoid';
import { copySet, currentShape } from './../shapes';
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
    var shape = findShapeById(id)
    if (!shape) return
    shape.show = !shape.show
}

/**
 * todo:根据ID寻找图形的属性
 *
 * */
export const findShapeById = (id: string): IShapeProps | undefined => {
    return shapeList.value.find(e => {
        if (e.id === id) {
            return e
        }
    })
}
/* 复制一个组件 */
export const copyShape = () => {
    if (!currentShape.value.id) return
    copySet.add(currentShape.value)
}

export const pasteShape = () => {
    Array.from(copySet).forEach(shape => {
        shape.id = nanoid()
        var newShape = JSON.parse(JSON.stringify(shape))
        addShape(newShape)
    })
}