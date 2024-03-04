<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="roleData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: roleQuery.pageSize,
        total: roleQuery.total,
        current: roleQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: roleKeys,
        onChange,
      }"
      rowKey="roleId"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import type { Role } from '@/api/modules/auth/role/role';
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { loadRoleData, roleColumns, roleData, roleKeys, roleQuery } from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  roleKeys.value = keys;
};

const columns =
  findColumnByName('field')?.selected ||
  roleColumns.filter(e => {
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
  roleQuery.value.pageNum = pagination.current;
  roleQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    roleQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadRoleData();
};
onMounted(async () => {
  loadRoleData();
});

const customRow = (record: Role) => {
  return {
    onClick: () => {
      if (roleKeys.value.includes(record.roleId)) {
        roleKeys.value = roleKeys.value.filter(e => e !== record.roleId);
      } else {
        roleKeys.value.push(record.roleId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadRoleData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/types
