import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from "pinia";
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import directives from "./directives/index"
import MyComponents from "@/components/index"
import plugins from "./plugins"
import { setCommand } from './plugins/command';
import router from './router/index'
import ArcoVueIcon from '@arco-design/web-vue/es/icon';
import ArcoVue from '@arco-design/web-vue/es/arco-vue';
import '@arco-design/web-vue/dist/arco.css';
import "in-less";
import "@/assets/style/index.scss";
import 'normalize.css/normalize.css'
import "@/event/index";
import "@/api/service/index";
import i18n from './i18n'


const pinia = createPinia()
var app = createApp(App)
/* 全局错误 */
app.config.errorHandler = (err: any) => {
    setCommand(err)
}

pinia.use(piniaPluginPersistedstate);

app.use(i18n)
app.use(MyComponents)
app.use(router)
app.use(plugins)
app.use(directives)
app.use(ArcoVue)
app.use(pinia);
app.use(ArcoVueIcon);
app.mount('#app')
