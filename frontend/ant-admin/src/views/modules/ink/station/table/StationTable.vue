<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="stationData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: stationQuery.pageSize,
        total: stationQuery.total,
        current: stationQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: stationKeys,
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
import { loadStationData, stationColumns, stationData, stationKeys, stationQuery } from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  stationKeys.value = keys;
};

const columns =
  findColumnByName('station')?.selected ||
  stationColumns.filter(e => {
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
  stationQuery.value.pageNum = pagination.current;
  stationQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    stationQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadStationData();
};

onMounted(async () => {
  loadStationData();
});

const customRow = (record: any) => {
  return {
    onClick: () => {
      if (stationKeys.value.includes(record.id)) {
        stationKeys.value = stationKeys.value.filter(e => e !== record.id);
      } else {
        stationKeys.value.push(record.id);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadStationData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/types
