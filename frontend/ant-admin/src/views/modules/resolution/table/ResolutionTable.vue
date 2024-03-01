<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="resolutionData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="resolutionLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: resolutionQuery.pageSize,
        total: resolutionQuery.total,
        current: resolutionQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: resolutionKeys,
        onChange,
      }"
      rowKey="resolutionId"
    >
      <template #bodyCell="{ record, column }">
        <template v-if="column.key === 'color'">
          {{ getLabel(record.color, deviceColorOptions) }}
        </template>
        <template v-if="column.key === 'toRotate'">
          <CheckOutlined v-if="record.toRotate.toString() === '1'" style="color: var(--green)" />
          <CloseOutlined v-else style="color: var(--red)"></CloseOutlined>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import type { Field } from '@/api/modules/field/types';
import type { Resolution } from '@/api/modules/resolution/types';
import { deviceColorOptions } from '@/data/options/management';
import { getLabel } from '@/data/options/utils';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import { CheckOutlined } from '@ant-design/icons-vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import {
  loadResolutionData,
  resolutionColumns,
  resolutionData,
  resolutionKeys,
  resolutionLoading,
  resolutionQuery,
} from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  resolutionKeys.value = keys;
};

const columns =
  findColumnByName('resolution')?.selected ||
  resolutionColumns.filter(e => {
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
  resolutionQuery.value.pageNum = pagination.current;
  resolutionQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    resolutionQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadResolutionData();
};
onMounted(async () => {
  loadResolutionData();
});

const customRow = (record: Resolution) => {
  return {
    onClick: () => {
      if (resolutionKeys.value.includes(record.resolutionId)) {
        resolutionKeys.value = resolutionKeys.value.filter(e => e !== record.resolutionId);
      } else {
        resolutionKeys.value.push(record.resolutionId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

/* curd */

defineExpose({
  loadResolutionData,
});
</script>

<style lang="scss" scoped></style>
@/api/modules/ink-screen/field/types @/api/modules/ink-screen/resolution/types
