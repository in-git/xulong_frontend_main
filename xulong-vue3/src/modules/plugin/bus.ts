import { Component, markRaw, ref } from 'vue';
/* 字体高级配置 */
import SvgPanelVue from './SvgPanel.vue';
import CanvasPanel from './CanvasPanel.vue';
import TextAdvance from "@/modules/plugin/TextAdvance.vue";
// import ImagePanel from "@/modules/plugin/ImagePanel.vue";
export enum PanelEnum {
    SVG = "SVG",
    CANVAS = "CANVAS",
    // IMAGE_PANEL = "IMAGE_PANEL",
    TEXT_ADVANCE = "TEXT_ADVANCE"
}
type PanelType = {
    component: Component,
    name: string
}
let map: any = {
    SVG: {
        component: SvgPanelVue,
        name: "SVG"
    },
    CANVAS: {
        component: CanvasPanel,
        name: "CANVAS"
    },
    TEXT_ADVANCE: {
        component: TextAdvance,
        name: "TEXT_ADVANCE"
    },
    // IMAGE_PANEL: {
    //     component: ImagePanel,
    //     name: "IMAGE_PANEL"
    // },
}
export const componentList = ref(new Set<PanelType>)
/* 添加组件 */
export const addPanelComponent = (componentName: PanelEnum) => {
    var component = map[componentName]
    componentList.value.add(markRaw(component))
}

/* 删除组件 */
export const deletePanelComponent = (name: PanelEnum) => {
    var component = map[name]
    componentList.value.delete(markRaw(component))
}

/* 全局弹窗错误警告 */
export const warningConfig = ref({
    show: false,
    content: ""
})

export const globalWarning = (show = true, info?: string) => {
    warningConfig.value.show = show
    warningConfig.value.content = info || ''
}
