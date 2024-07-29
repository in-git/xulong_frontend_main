<template>
  <div>
    <a-tag v-if="`${major}` === E_MAJOR.MAIN">{{ t["主"] }}</a-tag>
    <a-tag v-else>{{ t["副"] }}</a-tag>
  </div>
</template>

<script setup lang="ts">
import { E_MAJOR } from "@/api/service/template/types";
import translate from "@/hook/useTranslate";

const t = translate("模板模块");

defineProps<{
  major: E_MAJOR;
}>();
</script>

<style lang="scss" scoped></style>
