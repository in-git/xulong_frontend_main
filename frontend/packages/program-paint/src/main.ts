import { createApp } from 'vue';
import { createPinia } from 'pinia';
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate';
import ArcoVueIcon from '@arco-design/web-vue/es/icon';
import ArcoVue from '@arco-design/web-vue/es/arco-vue';
import directives from './directives/index';
import plugins from './plugins';
import router from './router/index';
import App from './App.vue';

import '@arco-themes/vue-xl-purple/index.less';
import 'in-less';
import '@/assets/style/index.scss';

const pinia = createPinia();
const app = createApp(App);

pinia.use(piniaPluginPersistedstate);

app.use(router);
app.use(plugins);
app.use(directives);
app.use(ArcoVue);
app.use(pinia);
app.use(ArcoVueIcon);

app.mount('#app');
