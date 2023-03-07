import { axiosPlugin } from './api/config/index';
import { createApp } from "vue";
import router from "./router";


import piniaPersist from 'pinia-plugin-persist'
import { createPinia } from "pinia";
import myDirectives from "./directives/index"
import App from "@/App.vue";
import "in-less";
/* 导入本地组件 */


const pinia = createPinia()
const app = createApp(App);

pinia.use(piniaPersist);


app.use(myDirectives)
app.use(router);
app.use(axiosPlugin);
app.use(pinia);
app.mount("#app");