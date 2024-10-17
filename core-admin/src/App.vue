<template>
  <div>
    <a-config-provider :size="'small'" :locale="comLang || enUS">
      <HomeVue></HomeVue>
    </a-config-provider>
  </div>
</template>

<script setup lang="ts">
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import th from "@arco-design/web-vue/es/locale/lang/th-th";
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import { computed } from "vue";
import HomeVue from "./views/admin/layout/HomeVue.vue";

const comLang = computed(() => {
  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th
  };
  return locales[import.meta.env.VITE_LANG] || "en";
});
</script>
