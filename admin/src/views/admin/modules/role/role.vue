<template>
  <div>
    <DataTable v-if="!allowEditMenu"></DataTable>
    <DataForm v-else></DataForm>
  </div>
</template>

<script setup lang="ts">
import { userMenus } from '@/api/modules/user/utils';
import { list } from './data/curd';
import { allowEditMenu } from './data/data';
import { resetForm } from './data/form';
import DataForm from './pages/data-form.vue';
import DataTable from './pages/data-table.vue';

onMounted(() => {
  userMenus;
  list();
});

onUnmounted(() => {
  resetForm();
  allowEditMenu.value = false;
});
</script>

<style lang="scss" scoped></style>
