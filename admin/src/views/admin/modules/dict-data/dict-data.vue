<template>
  <div>
    <DataTable v-if="!allowEditMenu"></DataTable>
    <DataForm v-else></DataForm>
  </div>
</template>

<script setup lang="ts">
import { list } from './data/curd';
import { allowEditMenu, query } from './data/data';
import { resetForm } from './data/form';
import DataForm from './pages/data-form.vue';
import DataTable from './pages/data-table.vue';

const route = useRoute();
onMounted(() => {
  console.log('===========');

  const routerQuery = route.query;
  if (routerQuery.type) {
    query.value.dictType = `${routerQuery.type}`;
  }

  list();
});

onUnmounted(() => {
  resetForm();
  allowEditMenu.value = false;
});
</script>

<style lang="scss" scoped></style>
