import { App } from 'vue'
import icon from "./icons/index.vue"
import switchIcon from "./icons/switch-icon.vue"
import collapse from "./collapse/index.vue"
import checkbox from "./checkbox/index.vue"
import xlistItem from "./list-item/index.vue"
import button from "./button/index.vue"
import colorInput from "./input/color-input.vue"
import buttonGroup from "./button/button-group.vue"
import tab from "./tabbar/tab.vue"
import drag from "./drag/index.vue"
import input from "./input/index.vue"
import xTextImage from "./text/text-image.vue"
import  xDragHeader from "./drag/header.vue"
export let components = [
    icon,
    collapse,
    xTextImage,
    checkbox,
    switchIcon,
    xlistItem,
    button,
    buttonGroup,
    colorInput,
    drag,
    tab,
    input,
    xDragHeader,
]

/**
 * todo: 导出所有组件
 *
 * */
export default {
    install: (app: App) => {
        components.forEach(component => {
            app.component(component.name, component)
        })
    }
}
