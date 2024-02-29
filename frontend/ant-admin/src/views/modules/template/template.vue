<template>
  <div class="system-module">
    <TemplateHead></TemplateHead>
    <TemplateTable></TemplateTable>
  </div>
</template>

<script setup lang="ts">
import { closeWin } from '@/data/config/window';
import TemplateHead from './head/TemplateHead.vue';
import TemplateTable from './table/TemplateTable.vue';

onUnmounted(() => {
  closeWin('template');
});
</script>

<style lang="scss" scoped></style>
