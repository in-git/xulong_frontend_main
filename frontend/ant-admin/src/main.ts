import Antd from 'ant-design-vue';
import 'ant-design-vue/dist/reset.css';
import { createPinia } from 'pinia';
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate';
import { createApp } from 'vue';
import App from './App.vue';
import directive from './directive';
import router from './router';

import '@surely-vue/table/dist/index.less';
import 'in-less';
import './style/index.scss';

const app = createApp(App);
const pinia = createPinia();
pinia.use(piniaPluginPersistedstate);
app.use(router);
app.use(Antd);
app.use(pinia);
app.use(directive);
app.mount('#app');
