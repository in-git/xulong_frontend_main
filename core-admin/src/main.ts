import "@/assets/style/index.scss";
import "@arco-design/web-vue/dist/arco.css";
import ArcoVue from "@arco-design/web-vue/es/arco-vue";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { createPinia } from "pinia";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import "uno.css";
import { renderRouters } from "./api/service/common";
import { setProfile } from "./api/service/user/utils";
import App from "./App.vue";
import directives from "./directives/index";
import { getLangList } from "./i18n";
import router from "./router/index";
import { getToken, setToken } from "./store/modules/user/utils";
import { getStoreConfig } from "./views/admin/system/system";

const app = createApp(App);

const bootstrap = async () => {
  await getLangList();

  const pinia = createPinia();

  pinia.use(piniaPluginPersistedstate);
  app.use(pinia);

  await renderRouters();
  app.use(router);
  app.use(directives);
  app.use(ArcoVue);
  app.use(ArcoVueIcon);

  /* 解析路由传过来的token */
  const url = window.location.href.split("#")[1] || "";
  const hasToken = url?.includes("token");

  if (hasToken) {
    const [, auth = ""] = url.split("=");
    setToken(auth);
    getStoreConfig();
    await renderRouters();

    await setProfile();
    router.push({ path: "/home/home" });
  } else {
    const token = getToken();
    if (token) {
      router.push({ path: "/home/home" });
    }
  }

  app.mount("#app");
};
bootstrap();
