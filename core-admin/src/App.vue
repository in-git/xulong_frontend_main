<template>
  <a-config-provider :size="'small'" :locale="comLang || enUS">
    <HomeVue></HomeVue>
  </a-config-provider>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { computed, watch } from "vue";
import { useRoute } from "vue-router";
import HomeVue from "./views/admin/layout/HomeVue.vue";
import { setToken } from "./store/modules/user/utils";
import { setProfile } from "./api/service/user/utils";
import { goHome } from "./views/login/routers";

const route = useRoute();
const comLang = computed(() => {
  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th
  };
  return locales[import.meta.env.VITE_LANG] || "en";
});

watch(
  route,
  async () => {
    const { hash } = window.location; // 获取 URL 中的 hash 值
    const token = hash.split("=")[1]; // 假设 hash 的格式是 id=1，这里做了简单的拆分来获取 id 的值
    if (!token || token.length === 0) return;
    setToken(token);
    await setProfile();
    goHome();
  },
  {
    deep: true,
    immediate: true
  }
);
</script>
