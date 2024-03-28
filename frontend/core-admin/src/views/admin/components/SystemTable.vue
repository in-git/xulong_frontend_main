<template>
  <div class="system-table">
    <a-table
      v-model:selectedKeys="keys"
      :loading="table.loading"
      :bordered="false"
      size="medium"
      :columns="columns"
      :data="table.data"
      table-layout-fixed
      :row-selection="{
        showCheckedAll: true,
        type: 'checkbox',
        onlyCurrent: false
      }"
      :scroll="{ y: '760px' }"
      page-position="bottom"
      :row-key="table.rowKey"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true
      }"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
    >
      <template #optional>
        <slot name="optional"></slot>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { TableColumnData } from "@arco-design/web-vue";
import { ref, watch } from "vue";

const keys = ref<number[]>([]);

const emit = defineEmits(["update:selectedKeys", "update:query"]);
const props = defineProps<{
  table: TableConfig<any>;
  query: IQueryParams;
  columns: TableColumnData[];
  selectedKeys: number[];
  reload: any;
}>();
const pageChange = (pageNum: number) => {
  emit("update:query", {
    ...props.query,
    pageNum
  });
  props.reload();
};
const pageSizeChange = (pageSize: number) => {
  emit("update:query", {
    ...props.query,
    pageSize
  });
  props.reload();
};
watch(keys, () => {
  emit("update:selectedKeys", keys.value);
});
</script>

<style lang="scss" scoped></style>
