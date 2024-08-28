import ArcoVue from "@arco-design/web-vue/es/arco-vue";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { createPinia } from "pinia";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import { createApp } from "vue";
import App from "./App.vue";
import directives from "./directives/index";
import plugins from "./plugins";
import router, { globComponents, loadServiceComponents } from "./router/index";

import "@/assets/style/index.scss";
import "@arco-design/web-vue/dist/arco.css";
import "in-less";
import { getLangList } from "./i18n";

getLangList();
loadServiceComponents();

const pinia = createPinia();
const app = createApp(App);

pinia.use(piniaPluginPersistedstate);
app.use(router);
app.use(plugins);
app.use(directives);
app.use(ArcoVue);
app.use(ArcoVueIcon);
app.use(pinia);
app.mount("#app");
