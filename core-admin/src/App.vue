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
import { setToken } from "./store/modules/user/utils";
import { getStoreConfig } from "./views/admin/system/system";

const comLang = computed(() => {
  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th
  };
  return locales[import.meta.env.VITE_LANG] || "en";
});

const route = useRoute();

watch(
  () => route.query,
  async (query) => {
    const { token } = query;
    if (token && typeof token === "string") {
      setToken(token);
      getStoreConfig();
      await renderRouters();
      await setProfile();
      router.push({ name: "esl" });
    }
  },
  {
    deep: true,
    immediate: true
  }
);
</script>
