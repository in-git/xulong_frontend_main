import 'animate.css';
import Antd from 'ant-design-vue';

import { MotionPlugin } from '@vueuse/motion';
import { createPinia } from 'pinia';
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate';
import { createApp } from 'vue';
import App from './App.vue';
import './style/index.scss';
import router from './router';
import 'unocss';
import i18n from './i18';

const app = createApp(App);
const pinia = createPinia();
pinia.use(piniaPluginPersistedstate);

app.use(MotionPlugin);
// @ts-ignore
app.use(i18n);
app.use(Antd);
app.use(router);
app.use(pinia);
app.mount('#app');
