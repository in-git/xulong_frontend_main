import { App } from 'vue'
import icon from "./icons/index.vue"
import solidDiv from "./div/index.vue"
let components = [icon,solidDiv]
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
