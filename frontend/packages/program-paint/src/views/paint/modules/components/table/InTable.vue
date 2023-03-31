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
import { TableColumnData, TableRowSelection } from "@arco-design/web-vue";
import { ref } from "vue";
const props = defineProps({
  data: [] as Array<any>,
  columns: {
    type: Array<TableColumnData>,
  },
});
const rowSelection = ref<TableRowSelection>({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});
const selectedKeys = ref([]);
</script>

<style lang="scss" scoped></style>
