import { ref } from 'vue';
export let shapeComponents = ref()

/* 关闭组件 */
export const closeComponent = () => {
    shapeComponents.value = null
}