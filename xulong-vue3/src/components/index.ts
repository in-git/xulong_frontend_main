import { App } from 'vue'
import XIcon from "./icons/XIcon.vue"
let components = [XIcon,]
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
