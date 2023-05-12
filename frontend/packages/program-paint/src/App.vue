<template>
  <a-config-provider :locale="locale">
    <RouterView />
    <template #empty>
      <div class="flex flex-s w-100 text-center text-999">
         NULL
      </div>
    </template>
  </a-config-provider>
</template>

<script setup lang="ts">
import zhCN from "@arco-design/web-vue/es/locale/lang/zh-cn";
import enUS from "@arco-design/web-vue/es/locale/lang/en-us";
import { ref, computed } from "vue";
const locales: any = {
  "zh-CN": zhCN,
  "en-US": enUS,
};
const localeType = ref("es-ES");
const locale = computed(() => {
  return locales[localeType.value] || zhCN;
});
</script>

<style lang="scss" scoped></style>
