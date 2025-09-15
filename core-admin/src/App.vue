<template>
  <a-config-provider :size="'small'" :locale="comLang || enUS">
    <RouterView />
  </a-config-provider>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { setProfile } from "./api/service/user/utils";
import router from "./router";
import { getToken, setToken } from "./store/modules/user/utils";
import { getStoreConfig } from "./views/admin/system/system";

const comLang = computed(() => {
  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th
  };
  return locales[import.meta.env.VITE_LANG] || "en";
});
onMounted(async () => {
  /* 解析路由传过来的token */
  const url = window.location.href.split("#")[1] || "";
  const hasToken = url?.includes("token");

  if (hasToken) {
    const [, auth = ""] = url.split("=");
    setToken(auth);
    getStoreConfig();
    await renderRouters();

    await setProfile();
    // router.push({ name: "esl" });
    window.location.href = "/#/";
  } else {
    const token = getToken();
    if (token) {
      router.push({ name: "esl" });
    }
  }
});
</script>
