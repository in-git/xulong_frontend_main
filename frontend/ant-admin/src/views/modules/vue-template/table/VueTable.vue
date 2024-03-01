<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tableData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: tableQuery.pageSize,
        total: tableQuery.total,
        current: tableQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: tableKeys,
        onChange,
      }"
      rowKey="any"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import type { Field } from '@/api/modules/field/types';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import {
  loadTableData,
  tableColumns,
  tableData,
  tableKeys,
  tableLoading,
  tableQuery,
} from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  tableKeys.value = keys;
};

const columns =
  findColumnByName('field')?.selected ||
  tableColumns.filter(e => {
    e.align = 'center';
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    return e.default;
  });

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Field> | SorterResult<Field>[],
) => {
  tableQuery.value.pageNum = pagination.current;
  tableQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    tableQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadTableData();
};
onMounted(async () => {
  loadTableData();
});

const customRow = (record: any) => {
  return {
    onClick: () => {
      if (tableKeys.value.includes(record.id)) {
        tableKeys.value = tableKeys.value.filter(e => e !== record.id);
      } else {
        tableKeys.value.push(record.id);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadTableData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/ink-screen/field/types
