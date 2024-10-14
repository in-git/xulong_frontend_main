import ArcoVue from "@arco-design/web-vue/es/arco-vue";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { createPinia } from "pinia";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import { createApp } from "vue";
import App from "./App.vue";
import directives from "./directives/index";
import plugins from "./plugins";
import router, { loadServiceComponents } from "./router/index";

import "@/assets/style/index.scss";
import "@arco-design/web-vue/dist/arco.css";
import "in-less";
import { getLangList } from "./i18n";

const app = createApp(App);

const bootstrap = async () => {
  await getLangList();
  const pinia = createPinia();
  loadServiceComponents();

  pinia.use(piniaPluginPersistedstate);
  app.use(router);
  app.use(plugins);
  app.use(directives);
  app.use(ArcoVue);
  app.use(ArcoVueIcon);
  app.use(pinia);
  app.mount("#app");
};
bootstrap();
