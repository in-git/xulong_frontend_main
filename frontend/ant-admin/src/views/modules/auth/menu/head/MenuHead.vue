<template>
  <div>
    <TableHead
      title="Menu List"
      @reload="loadMenuData"
      v-model:keyword="menuQuery.menuName"
      @search="loadMenuData"
      @clear="clear"
      @reset="clear"
    ></TableHead>
  </div>
</template>

<script setup lang="ts">
import TableHead from '@/views/components/table-head/TableHead.vue';
import { loadMenuData, menuQuery } from '../table/data';

const clear = () => {
  menuQuery.value.menuName = '';
  loadMenuData();
};
</script>

<style lang="scss" scoped></style>
