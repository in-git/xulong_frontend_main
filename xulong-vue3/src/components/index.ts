import { App } from 'vue'
import icon from "./icons/index.vue"
import xdiv from "./div/index.vue"
import tabbar from "./tabbar/index.vue"
let components = [icon,xdiv,tabbar]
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
