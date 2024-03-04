<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="storeData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: storeQuery.pageSize,
        total: storeQuery.total,
        current: storeQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: storeKeys,
        onChange,
      }"
      rowKey="id"
    >
      <template #bodyCell="{ column }">
        <template v-if="column.key === 'optional'">
          <a-dropdown-button>Edit</a-dropdown-button>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import type { Store } from '@/api/modules/data/store/store';
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { loadStoreData, storeColumns, storeData, storeKeys, storeQuery } from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  storeKeys.value = keys;
};

const columns =
  findColumnByName('field')?.selected ||
  storeColumns.filter(e => {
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
  storeQuery.value.pageNum = pagination.current;
  storeQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    storeQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadStoreData();
};
onMounted(async () => {
  loadStoreData();
});

const customRow = (record: Store) => {
  return {
    onClick: () => {
      if (storeKeys.value.includes(record.id)) {
        storeKeys.value = storeKeys.value.filter(e => e !== record.id);
      } else {
        storeKeys.value.push(record.id);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadStoreData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/types @/api/modules/data/store/store
