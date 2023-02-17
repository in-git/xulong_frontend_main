import { ref } from 'vue';
import { IShapeProps } from '../interface/IShape';


/* 核心列表 */
export const shapeList = ref<Array<IShapeProps>>([])


/* 当前激活的绘图 */
export const currentShapeType = ref()