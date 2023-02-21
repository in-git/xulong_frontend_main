import { nanoid } from 'nanoid';
import { IShapeProps } from './../interface/IShape';
import { ref } from 'vue';
import { rectConfig, shapeProps } from './shape.config';

/* 核心列表 */
export const shapeList = ref<Array<IShapeProps>>([])

/* 多选 */
export const mutipleSelectMode = ref(false)

/* 多选列表 */
export const selectSet = ref(new Set<string>);

/**
 * todo: 往SET里面添加ID
 *
 * */
export const addIdInSet = (item: IShapeProps) => {
    if (mutipleSelectMode.value) {
        selectSet.value.add(item.id)
    }
    else {
        selectSet.value.clear()
        selectSet.value.add(item.id)
    }
}

/* 当前激活的绘图 */
export const currentShape = ref<IShapeProps>(shapeProps)


/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.id = nanoid()
    shapeList.value.push({ ...rectConfig })
}

