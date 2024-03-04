<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="userData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: userQuery.pageSize,
        total: userQuery.total,
        current: userQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: userKeys,
        onChange,
      }"
      rowKey="userId"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import type { UserProfile } from '@/api/modules/auth/user/types';
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { loadUserData, userColumns, userData, userKeys, userQuery } from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  userKeys.value = keys;
};

const columns =
  findColumnByName('field')?.selected ||
  userColumns.filter(e => {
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
  userQuery.value.pageNum = pagination.current;
  userQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    userQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadUserData();
};
onMounted(async () => {
  loadUserData();
});

const customRow = (record: UserProfile) => {
  return {
    onClick: () => {
      if (userKeys.value.includes(record.userId)) {
        userKeys.value = userKeys.value.filter(e => e !== record.userId);
      } else {
        userKeys.value.push(record.userId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadUserData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/types
