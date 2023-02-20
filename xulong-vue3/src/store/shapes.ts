import { IShapeProps } from './../interface/IShape';
import { ref } from 'vue';
import { rectConfig } from './shape.config';

/* 核心列表 */
export const shapeList = ref<Array<IShapeProps>>([])


/* 当前激活的绘图 */
export const currentShapeType = ref()


/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    shapeList.value.push(rectConfig)
}