<template>
  <div class="field system-module">
    <FiledHead></FiledHead>
    <FiledTable ref="fieldRef"></FiledTable>
  </div>
</template>

<script setup lang="ts">
import { clearWin } from '@/data/config/window';
import FiledHead from './head/FieldHead.vue';
import FiledTable from './table/FiledTable.vue';
const fieldRef = ref();

onUnmounted(() => {
  clearWin();
});
</script>

<style lang="scss" scoped>
.field {
}
</style>
