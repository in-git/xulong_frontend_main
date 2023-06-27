<template>
  <div>
    <a-config-provider :locale="locale">
      <RouterView />
      <!-- <template #empty> NULL </template> -->
    </a-config-provider>
  </div>
</template>

<script setup lang="ts">
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import { ref, computed } from "vue";
import { getLanguage } from "./store/modules/system/system.utils";
const lang = getLanguage().value;
const locales: any = {
  zh: zhCN,
  en: enUS,
};
const locale = computed(() => {
  return locales[lang.local] || zhCN;
});
</script>

<style lang="scss" scoped></style>
