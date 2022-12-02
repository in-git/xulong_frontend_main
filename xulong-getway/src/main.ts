import { axiosPlugin } from './api/config/index';
import { createApp } from "vue";
import router from "./router";
import Antd from 'ant-design-vue';
import piniaPersist from 'pinia-plugin-persist'
import { createPinia } from "pinia";
import 'ant-design-vue/dist/antd.css';
import App from "@/App.vue";
import "in-less";

const pinia = createPinia()
const app = createApp(App);

pinia.use(piniaPersist);

/* 导入本地组件 */
app.use(Antd)
app.use(router);
app.use(axiosPlugin);
app.use(pinia);
app.mount("#app");