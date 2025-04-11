<template>
  <a-table
    :columns="columns"
    :pagination="{
      current: query.pageNum,
      total: query.total,
      pageSize: query.pageSize
    }"
    @page-change="pageChange"
    :data="table.data"
    :row-selection="{
      type: rowSelection
    }"
    :loading="table.loading"
    @select="onSelect"
    :row-key="table.rowKey"
    v-model:selectedKeys="props.table.keys"
  >
  </a-table>
</template>

<script setup lang="ts">
import { IQuery, TableConfig } from "@/interface/http/IAxios";
import { TableColumnData, TableData } from "@arco-design/web-vue";
const emit = defineEmits(["getList", "search", "select"]);

const props = withDefaults(
  defineProps<{
    query: IQuery;
    table: TableConfig<any>;
    columns: TableColumnData[];
    rowSelection?: "radio" | "checkbox";
  }>(),
  {
    rowSelection: "radio"
  }
);
const onSelect = (rowKeys: string[], rowKey: string, record: TableData) => {
  emit("select", {
    rowKeys,
    rowKey,
    record
  });
};
const pageChange = (pageNum: number) => {
  props.query.pageNum = pageNum;
  emit("getList");
};
</script>

<style lang="scss" scoped></style>
