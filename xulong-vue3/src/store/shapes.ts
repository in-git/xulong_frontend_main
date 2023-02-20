import { ref } from 'vue';
import { NodeConfig } from 'konva/lib/Node';

/* 核心列表 */
export const shapeList = ref<Array<NodeConfig>>([])


/* 当前激活的绘图 */
export const currentShapeType = ref()

