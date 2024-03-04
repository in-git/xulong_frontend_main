<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="recordData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: recordQuery.pageSize,
        total: recordQuery.total,
        current: recordQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: recordKeys,
        onChange,
      }"
      rowKey="any"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { loadRecordData, recordColumns, recordData, recordKeys, recordQuery } from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  recordKeys.value = keys;
};

const columns =
  findColumnByName('record')?.selected ||
  recordColumns.filter(e => {
    e.align = 'center';
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    return e.default;
  });

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<any> | SorterResult<any>[],
) => {
  recordQuery.value.pageNum = pagination.current;
  recordQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    recordQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadRecordData();
};
onMounted(async () => {
  loadRecordData();
});

const customRow = (record: any) => {
  return {
    onClick: () => {
      if (recordKeys.value.includes(record.id)) {
        recordKeys.value = recordKeys.value.filter(e => e !== record.id);
      } else {
        recordKeys.value.push(record.id);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadRecordData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/types
