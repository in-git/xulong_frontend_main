<template>
  <div>
    <DataHead />
    <a-table
      @change="pageChange"
      class="mt-4"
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
          <XConfirm @confirm="remove(record[column.key])">
            <a-button danger type="text">{{ t('删除') }}</a-button>
          </XConfirm>
        </template>
        <template v-else-if="column.key === 'goodsPhoto'">
          <div class="w-[100%] flex justify-center gap-4">
            <XImage v-if="record.goodsPhoto" :src="record.goodsPhoto" :height="84"></XImage>
            <a-card class="plus-button" @click="selectImage(record as Goods)">
              <PlusOutlined />
            </a-card>
          </div>
        </template>
        <template v-else-if="column.key === 'video'">
          <div class="w-[100%] flex justify-center gap-4" @click="selectVideo(record as Goods)">
            <video
              v-if="record.goodsVideo"
              :height="84"
              controls
              :width="120"
              controlslist="nodownload"
              :src="record.goodsVideo"
            ></video>
            <a-card class="plus-button">
              <PlusOutlined />
            </a-card>
          </div>
        </template>
      </template>
    </a-table>
    <FileSelector
      v-model:selected="form.goodsPhoto"
      v-model:visible="imageSelectorVisible"
      :type="LIBRARY_ENUM.IMAGE"
      @select="save"
    ></FileSelector>
    <FileSelector
      v-model:selected="form.goodsVideo"
      v-model:visible="videoSelectorVisible"
      :type="LIBRARY_ENUM.VIDEO"
      @select="save"
    ></FileSelector>
  </div>
</template>

<script setup lang="ts">
import { formatColumns, notify } from '@/utils/common/common';
import { columnsRef } from '../data/columns';
import { list, edit, remove } from '../data/curd';
import { query, table } from '../data/data';
import { form } from '../data/form';
import { useArrayFilter } from '@vueuse/core';
import type { TablePaginationConfig } from 'ant-design-vue';
import type { FilterValue, SorterResult } from 'ant-design-vue/es/table/interface';
import DataHead from './data-head.vue';

const { t } = useI18n();
import { updateGoods, type Goods } from '@/api/modules/data/goods';
import { LIBRARY_ENUM } from '@/enum/system';

const imageSelectorVisible = ref(false);
const videoSelectorVisible = ref(false);
/* 行事件 */
const customRow = (record: Goods) => {
  return {
    onClick() {
      let rowKey = table.value.rowKey;
      const id = (record as any)[rowKey];
      form.value = record;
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

const selectImage = (item: Goods) => {
  form.value = item;
  imageSelectorVisible.value = true;
};
const selectVideo = (item: Goods) => {
  form.value = item;
  videoSelectorVisible.value = true;
};

const save = async () => {
  const { data } = await updateGoods(form.value);
  notify(data);
};
const computedColumns = computed(() =>
  columnsRef.value.map(e => {
    e.title = t(e.title);
    return e;
  }),
);
</script>

<style lang="scss" scoped>
.plus-button {
  width: 84px;
  height: 84px;
  border: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
</style>
