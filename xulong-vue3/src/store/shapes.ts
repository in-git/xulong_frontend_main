import { nanoid } from 'nanoid';
import { IShapeProps } from './../interface/IShape';
import { ref } from 'vue';
import { rectConfig } from './shape.config';

/* 核心列表 */
export const shapeList = ref<Array<IShapeProps>>([])

export const selectSet = ref(new Set)
/* 当前激活的绘图 */
export const currentShapeType = ref()


/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.id = nanoid()
    shapeList.value.push({...rectConfig})
}


