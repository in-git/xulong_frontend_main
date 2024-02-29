<template>
  <div class="field system-module">
    <FiledHead></FiledHead>
    <FiledTable></FiledTable>
  </div>
</template>

<script setup lang="ts">
import { clearWin } from '@/data/config/window';
import FiledHead from './head/FieldHead.vue';
import FiledTable from './table/FiledTable.vue';

onUnmounted(() => {
  clearWin();
});
</script>

<style lang="scss" scoped>
.field {
}
</style>
