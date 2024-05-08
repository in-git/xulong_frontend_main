<template>
  <a-config-provider :locale="locales[lang.local] || enUS">
    <HomeVue></HomeVue>
  </a-config-provider>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { getLanguage } from "./store/modules/system/system.utils";
import HomeVue from "./views/admin/layout/HomeVue.vue";

const lang = getLanguage().value;

const locales: any = {
  zh: zhCN,
  en: enUS,
  lg_4: th
};
</script>
