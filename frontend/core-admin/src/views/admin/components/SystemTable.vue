<template>
  <div class="system-table">
    <a-table
      v-model:selectedKeys="keys"
      :loading="table.loading"
      :bordered="false"
      size="medium"
      :columns="formatColumns(columns)"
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
      @row-click="rowClick"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
    >
      <template #optional="{ record }">
        <slot name="optional" :record="record"></slot>
      </template>
      <template #status="{ record }">
        <slot name="status" :record="record">
          <a-switch
            v-model="record.status"
            unchecked-value="0"
            checked-value="1"
            disabled
            size="small"
          ></a-switch>
        </slot>
      </template>
      <template #image="{ record, column }">
        <a-image height="50" :src="getImageSrc(column, record)"></a-image>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { formatColumns } from "@/utils/form";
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
const rowClick = (record: any) => {
  keys.value = [record[props.table.rowKey]];
};
const getImageSrc = (column: TableColumnData, record: any) => {
  return record[column.dataIndex!];
};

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
