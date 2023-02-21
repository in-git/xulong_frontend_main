import { App } from 'vue'
import icon from "./icons/index.vue"
import xdiv from "./div/index.vue"
import tabbar from "./tabbar/index.vue"
import collapse from "./collapse/index.vue"
import listItem from "./list-item/index.vue"
import complexInput from "./input/complex-input.vue"
import dropdown from "./dropdown/index.vue"
let components = [icon, xdiv, tabbar, collapse, listItem, complexInput, dropdown]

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
