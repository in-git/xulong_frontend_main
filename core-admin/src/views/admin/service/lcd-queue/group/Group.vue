<template>
  <div>
    <a-button type="primary" class="mb-[1rem]" @click="list">刷新</a-button>
    <a-table
      v-model:selected-keys="keys"
      :columns="formatColumns(columns.columns, '下发记录')"
      row-key="batchName"
      @row-click="getDetail"
      :data="table.data"
      :row-selection="{
        selectedRowKeys: keys
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
      :scroll="{
        x: '110%'
      }"
    >
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { keys, query, table } from "./table";
import columns from "../data/group.column";
import { getDetail, list } from "./curd";
import { formatColumns } from "@/utils/form";

onMounted(() => {
  list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};

const pageSizeChange = (pageSize: number) => {
  query.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
