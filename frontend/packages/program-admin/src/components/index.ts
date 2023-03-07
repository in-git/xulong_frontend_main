import { App } from 'vue';
import xIconVue from './icon/index.vue';
const components = [xIconVue]

export default {
    install(app: App) {
        components.forEach(com => {
            app.component(com.name, com)
        })
    }
}