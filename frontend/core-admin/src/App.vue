<template>
  <a-config-provider :size="'small'" :locale="comLang || enUS">
    <HomeVue v-if="store.$state.token"></HomeVue>
    <LoginVue v-else></LoginVue>
  </a-config-provider>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { computed, watch, onMounted } from "vue";
import { useMagicKeys } from "@vueuse/core";
import HomeVue from "./views/admin/layout/HomeVue.vue";
import LoginVue from "./views/login/LoginVue.vue";
import { userStore } from "./store/modules/user/user";
import { getLangList, langList } from "./i18n";

onMounted(async () => {
  langList.value = await getLangList();
});
const keys = useMagicKeys();
const shiftCtrlF10 = keys["Shift+Ctrl+F10"];
const store = userStore();
const comLang = computed(() => {
  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th
  };
  return locales[import.meta.env.VITE_LANG] || "en";
});
/* 清空本地配置 */
watch(shiftCtrlF10, (v) => {
  if (v) {
    localStorage.clear();
    window.location.reload();
  }
});
</script>
