<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tableData"
      :columns="
        findColumnByName('field')?.selected ||
        filedColumns.filter(e => {
          e.align = 'center';
          e.ellipsis = true;
          return e.default;
        })
      "
      :scroll="{ y: page.$state.pagination.height }"
      :loading="loading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: filedQuery.pageSize,
        total: filedQuery.total,
        current: filedQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: selectedRowKeys,
        onChange,
      }"
      rowKey="fieldId"
    >
      <template #bodyCell="{ column, text, record }">
        <template v-if="column.key === 'optional'">
          <a-dropdown trigger="click">
            <a @click.prevent>
              More
              <EllipsisOutlined />
            </a>
            <template #overlay>
              <a-menu style="height: fit-content">
                <a-menu-item>
                  <a-button type="link" @click="edit(record as Field)">
                    <EditOutlined />
                    Edit
                  </a-button>
                </a-menu-item>
                <a-menu-item>
                  <a-button danger type="link">
                    <DeleteFilled />
                    Delete
                  </a-button>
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
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listField } from '@/api/modules/field/field';
import type { Field } from '@/api/modules/field/types';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import { DeleteFilled, EditOutlined, EllipsisOutlined } from '@ant-design/icons-vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { fieldForm } from '../form/data';
import { openFieldForm } from '../head/data';
import { filedColumns, filedQuery } from './data';

const page = pageStore();
const loading = ref(false);
const selectedRowKeys = ref<Key[]>([]);
const tableData = ref<Field[]>();
const loadTableData = async () => {
  loading.value = true;
  const { data } = await listField(filedQuery.value);
  tableData.value = data.rows;
  loading.value = false;
  filedQuery.value.total = data.total;
};
const onChange = (keys: Key[]) => {
  selectedRowKeys.value = keys;
};

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Field> | SorterResult<Field>[],
) => {
  console.log('--');

  filedQuery.value.pageNum = pagination.current;
  filedQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    filedQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadTableData();
};
onMounted(async () => {
  loadTableData();
});

/* curd */

const edit = (item: Field) => {
  fieldForm.value = item;
  openFieldForm();
};
</script>

<style lang="scss" scoped></style>
