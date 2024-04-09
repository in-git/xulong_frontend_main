<template>
  <div class="container p-12">
    <a-card
      :bordered="false"
      :body-style="{ padding: '0 12px' }"
      :header-style="{ padding: '0 12px' }"
    >
      <template #title> 查询表格 </template>
      <TableHead />
      <a-table
        :data="sizeTable.data"
        :bordered="false"
        :columns="formatColumns(columns.sizeColumns)"
      ></a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/column";
import { sizeList } from "../data/curd";
import { sizeTable } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

onMounted(async () => {
  await sizeList();
});
</script>

<style lang="scss" scoped>
.container {
  height: 100%;
  background-color: white;
  ::v-deep(.arco-card-header) {
    border: none;
  }
}
</style>
