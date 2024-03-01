<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="fieldData"
      :columns="
        findColumnByName('field')?.selected ||
        filedColumns.filter(e => {
          e.align = 'center';
          e.ellipsis = true;
          return e.default;
        })
      "
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="fieldLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: fieldQuery.pageSize,
        total: fieldQuery.total,
        current: fieldQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: filedKeys,
        onChange,
      }"
      rowKey="fieldId"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'optional'">
          <a-dropdown trigger="click">
            <a @click.prevent>
              More
              <EllipsisOutlined />
            </a>
            <template #overlay>
              <a-menu style="height: fit-content">
                <a-menu-item @click="edit(record as Field)">
                  <EditOutlined />
                  Edit
                </a-menu-item>
                <a-menu-item @click="deleteSelected((record as Field).fieldId)">
                  <div style="color: var(--red)">
                    <DeleteFilled />
                    Delete
                  </div>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
        <template v-else-if="column.key === 'status'">
          <a-switch
            :un-checked-value="'1'"
            :checked-value="'0'"
            :checked="record.status"
            disabled
          ></a-switch>
        </template>
        <template v-else-if="column.key === 'fieldType'">
          <a-tag :color="colors[record.fieldType]">
            {{ getLabel(record.fieldType, filedOptions) }}
          </a-tag>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { delField } from '@/api/modules/ink-screen/field/field';
import type { Field } from '@/api/modules/ink-screen/field/types';
import { filedOptions } from '@/data/options/management';
import { getLabel } from '@/data/options/utils';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import { DeleteFilled, EditOutlined, EllipsisOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { fieldForm } from '../form/data';
import { openFieldForm } from '../head/data';
import {
  fieldData,
  fieldLoading,
  fieldQuery,
  filedColumns,
  filedKeys,
  loadFieldData,
} from './data';

const page = pageStore();

const colors = ['purple', 'yellow', 'red'];

const onChange = (keys: Key[]) => {
  filedKeys.value = keys;
};
const deleteSelected = async (key: string) => {
  const { data } = await delField([key]);
  message.success(data.msg);
  loadFieldData();
};
const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Field> | SorterResult<Field>[],
) => {
  fieldQuery.value.pageNum = pagination.current;
  fieldQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    fieldQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadFieldData();
};
onMounted(async () => {
  loadFieldData();
});

const customRow = (record: Field) => {
  return {
    onClick: () => {
      if (filedKeys.value.includes(record.fieldId)) {
        filedKeys.value = filedKeys.value.filter(e => e !== record.fieldId);
      } else {
        filedKeys.value.push(record.fieldId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

/* curd */

const edit = (item: Field) => {
  fieldForm.value = item;
  openFieldForm();
};

defineExpose({
  loadFieldData,
});
</script>

<style lang="scss" scoped></style>
