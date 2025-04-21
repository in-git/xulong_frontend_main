<template>
  <div>
    <DataHead />
    <a-table
      @change="pageChange"
      table-layout="fixed"
      class="mt-4"
      size="small"
      sticky
      :row-selection="{
        selectedRowKeys: table.keys,
        onChange: (k: any[]) => (table.keys = k),
      }"
      bordered
      :loading="table.loading"
      :pagination="{
        pageSize: query.pageSize,
        current: query.pageNum,
        total: query.total,
      }"
      :customRow="customRow"
      :rowKey="table.rowKey"
      :columns="formatColumns(computedColumns)"
      :data-source="table.data"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'operation'">
          <a-button type="link" @click="edit(record[table.rowKey])">
            {{ t('编辑') }}
            <EditOutlined />
          </a-button>
          <a-popover trigger="click" placement="left">
            <a-button type="link">
              改密
              <LockOutlined />
            </a-button>
            <template #content>
              <a-card title="修改密码">
                <a-input placeholder="请输入密码" v-model:value="password"></a-input>
                <a-button
                  @click="changePassword(record.userId)"
                  class="mt-4"
                  type="primary"
                  block
                  :disabled="!password"
                >
                  {{ t('保存') }}
                </a-button>
              </a-card>
            </template>
          </a-popover>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { formatColumns, notify } from '@/utils/common/common';
import { columnsRef } from '../data/columns';
import { list, edit, remove } from '../data/curd';
import { query, table } from '../data/data';
import { useArrayFilter } from '@vueuse/core';
import type { TablePaginationConfig } from 'ant-design-vue';
import type { FilterValue, SorterResult } from 'ant-design-vue/es/table/interface';
import DataHead from './data-head.vue';
import { resetPwd } from '@/api/modules/user/user';

const { t } = useI18n();
const password = ref<string>('');
const changePassword = async (id: string | number) => {
  const { data } = await resetPwd(password.value, id);
  notify(data);
};
/* 行事件 */
const customRow = (record: any) => {
  return {
    onClick() {
      let rowKey = table.value.rowKey;
      const id = (record as any)[rowKey];
      if (!table.value.keys.includes(id)) {
        table.value.keys.push(id);
      } else {
        table.value.keys = useArrayFilter(table.value.keys, e => e !== id).value;
      }
      table.value.keys = [id];
    },

    onDblclick() {
      edit();
    },
  };
};

/* 分页事件触发 */
const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<any> | SorterResult<any>[],
) => {
  if (pagination.current && pagination.pageSize) {
    query.value.pageNum = pagination.current;
    query.value.pageSize = pagination.pageSize;
  }
  if (!(sorter instanceof Array)) {
    query.value.isAsc = sorter.order === 'ascend' ? 'asc' : 'desc';
  }
  list();
};
const computedColumns = computed(() =>
  columnsRef.value.map(e => {
    e.title = t(e.title);
    return e;
  }),
);
</script>

<style lang="scss" scoped></style>
