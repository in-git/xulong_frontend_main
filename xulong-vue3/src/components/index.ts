import { App } from 'vue'
import icon from "./icons/index.vue"
import switchIcon from "./icons/switch-icon.vue"
import xdiv from "./div/index.vue"
import collapse from "./collapse/index.vue"
import listItem from "./list-item/index.vue"
import complexInput from "./input/number-input.vue"
import dropdown from "./dropdown/index.vue"
import checkbox from "./checkbox/index.vue"
import button from "./button/index.vue"
import colorInput from "./input/color-input.vue"
import buttonGroup from "./button/button-group.vue"
import dragHeader from "./drag/header.vue"
import dragBox from "./drag/index.vue"
import tab from "./tabbar/tab.vue"
import timeInput from "./input/time-input.vue"
import dateInput from "./input/date-input.vue"
import input from "./input/index.vue"
import textImage from "./text/text-image.vue"
import panelFullscreen from "./panel/fullscreen.vue"
export let components = [
    icon,
    xdiv,
    collapse,
    listItem,
    complexInput,
    dropdown,
    checkbox,
    switchIcon,
    button,
    buttonGroup,
    colorInput,
    dragBox,
    tab,
    timeInput,
    dateInput,
    textImage,
    input,
    panelFullscreen,
    dragHeader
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
