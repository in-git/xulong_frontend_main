<template>
 <a-table
      column-resizable
      hoverable
      stripe
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="columns"
      :data="data"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      ellipse
      row-key="templateName"
      v-bind="$attrs"
    >

    </a-table>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { TableHeader } from './types';
const props = defineProps({
  data: [] as Array<any>,
  columns: {
    type: Array<TableHeader>,
  },
});
const rowSelection = ref({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});
const selectedKeys = ref([]);
</script>

<style lang="scss" scoped></style>
