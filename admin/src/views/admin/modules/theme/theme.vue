<template>
  <div>
    <DataTable v-if="!allowEditMenu"></DataTable>
    <DataForm v-else></DataForm>
    <ThemeCanvas @update="list" v-model:visible="displayCanvas" :data="form" />
  </div>
</template>

<script setup lang="ts">
import ThemeCanvas from '@/views/board/theme-canvas/ThemeCanvas.vue';
import { list } from './data/curd';
import { allowEditMenu, displayCanvas } from './data/data';
import { form, resetForm } from './data/form';
import { getOptions } from './data/options';
import DataForm from './pages/data-form.vue';
import DataTable from './pages/data-table.vue';

onMounted(() => {
  getOptions();
  list();
});

onUnmounted(() => {
  resetForm();
  allowEditMenu.value = false;
});
</script>

<style lang="scss" scoped></style>
