<template>
  <div class="tag system-module">
    <HeadVue></HeadVue>
    <TableVue></TableVue>
  </div>
</template>

<script setup lang="ts">
import { clearWin } from '@/data/config/window';
import HeadVue from './head/Head.vue';
import TableVue from './table/Table.vue';

onUnmounted(() => {
  clearWin();
});
</script>

<style lang="scss" scoped>
.tag {
  height: 100%;
  overflow-y: auto;
}
</style>
