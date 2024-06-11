<template>
  <a-config-provider :size="'small'" :locale="locales[comLang] || enUS">
    <HomeVue v-if="getToken()"></HomeVue>
    <LoginVue v-else></LoginVue>
  </a-config-provider>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { computed } from "vue";
import { getToken } from "./store/modules/user/utils";
import HomeVue from "./views/admin/layout/HomeVue.vue";
import LoginVue from "./views/login/LoginVue.vue";

const isProduction = import.meta.env.VITE_APP_MODE === "development";

const comLang = computed(() => {
  return isProduction ? "zh" : "en";
});
const locales: any = {
  zh: zhCN,
  en: enUS,
  lg_4: th
};
</script>
