import { nanoid } from 'nanoid';
import { copySet, currentShape, selectSet } from './../shapes';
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
    shapeList.value.unshift(item)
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
    copySet.value = currentShape.value
}


/* 粘贴一个图形 */
export const pasteShape = () => {
    if (!copySet.value) return
    var newShape = JSON.parse(JSON.stringify(copySet.value))
    newShape.id = nanoid()
    newShape.z = getMaxIndex()
    var newShape = newShape
    addShape(newShape)
}

/* 获取最大的层级 */
export const getMaxIndex = () => {
    return shapeList.value.length + 1
}

/**
 * todo: 根据层级查找对象
 *
 * */
const findByZ = (z: number) => {
    return shapeList.value.find(item => {
        if (item.z === z) {
            return true
        }
    })
}


/* 向上移动一层 */
export const moveUpByZ = (z: number) => {
    if (z == getMaxIndex()) return
    var current = findByZ(z)
    var last = findByZ(z + 1)
    if (!current || !last) return
    let temp = 0;
    temp = current.z
    current.z = last.z;
    last.z = temp
    selectSet.value.clear()
    // resetShapeList()
}

export const resetShapeList = () => {
    shapeList.value = shapeList.value.sort((a: IShapeProps, b: IShapeProps) => {
        return b.z - a.z
    })
    unredo.save()
}