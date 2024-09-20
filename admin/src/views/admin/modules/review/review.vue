<template>
  <div>
    <DataTable v-if="!allowEditMenu"></DataTable>
  </div>
</template>

<script setup lang="ts">
import { list } from './data/curd';
import { allowEditMenu } from './data/data';
import { resetForm } from './data/form';
import DataTable from './pages/data-table.vue';

onMounted(() => {
  list();
});

onUnmounted(() => {
  resetForm();
  allowEditMenu.value = false;
});
</script>

<style lang="scss" scoped></style>
