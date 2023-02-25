import { ref } from 'vue';

/* 显示工具组的附加组件 */
export let showShapeComponents = ref()

/* 显示绘图的canvas */
export let showCanvasPanel = ref()

/* 关闭组件 */
export const closeComponent = () => {
    showShapeComponents.value = null
}