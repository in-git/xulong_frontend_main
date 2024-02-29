<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tableData"
      :columns="
        findColumnByName('tag')?.selected ||
        tagColumns.filter(e => {
          e.align = 'center';
          e.ellipsis = true;
          return e.default;
        })
      "
      :scroll="{ x: '100%', y: page.$state.pagination.height }"
      :loading="loading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: tagQuery.pageSize,
        total: tagQuery.total,
        current: tagQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: selectedRowKeys,
        onChange,
      }"
      rowKey="tagCode"
    >
      <template #bodyCell="{ column, text, record }">
        <!-- optional -->
        <template v-if="column.key === 'optional'">
          <a-dropdown trigger="click">
            <a @click.prevent>
              <MoreOutlined />
              <DownOutlined />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item>下发</a-menu-item>
                <a-menu-item>记录</a-menu-item>
                <a-menu-item @click="edit(record as Tag)" key="edit">编辑</a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
        <!-- image -->
        <template v-if="column.key === 'imgSrc'">
          <div class="flex gc-4 justify-center">
            <a-image :src="record.imgSrc" :height="60" :fallback="failure"></a-image>
          </div>
        </template>
        <!-- Color -->
        <template v-if="column.key === 'tagColor'">
          <div class="text-center">
            {{ getLabel(record.tagColor, deviceColorOptions) }}
          </div>
        </template>
        <!-- Product -->
        <template v-if="column.key === 'goodsName'">
          <div class="text-center">
            {{ record.goodsName }}
          </div>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listPriceTag } from '@/api/modules/tag/tag';
import type { Tag } from '@/api/modules/tag/types';
import failure from '@/assets/failure.png';
import { deviceColorOptions } from '@/data/options/esl';
import { getLabel } from '@/data/options/utils';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type { MoreOutlined } from '@ant-design/icons-vue';
import { useEventBus } from '@vueuse/core';
import type { Key } from 'ant-design-vue/es/_util/type';
import type { TablePaginationConfig } from 'ant-design-vue/es/table/Table';
import type { FilterValue, SorterResult } from 'ant-design-vue/es/table/interface';
import { showTagForm, tagForm } from '../form/data';
import { tagColumns, tagQuery } from './data';

const bus = useEventBus('tagTable');
const loading = ref(true);
const page = pageStore();
const tableData = ref<Tag[]>();
const selectedRowKeys = ref<Key[]>([]);

const loadTableData = async () => {
  loading.value = true;
  const { data } = await listPriceTag(tagQuery.value);
  tableData.value = data.rows;
  tagQuery.value.total = data.total;
  loading.value = false;
};

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Tag> | SorterResult<Tag>[],
) => {
  tagQuery.value.pageNum = pagination.current;
  tagQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    tagQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  tagQuery.value.isAsc = sorter.order?.includes('asc') ? 'asc' : 'desc';
  loadTableData();
};

onMounted(() => {
  loadTableData();
});

const onChange = (keys: Key[]) => {
  selectedRowKeys.value = keys;
};
bus.on((data: any) => {
  tagQuery.value.mType = data.filedList;
  tagQuery.value.scope = Number(data.scoped);
  tagQuery.value.keyword = data.keyword;
  loadTableData();
});

const edit = (tag: Tag) => {
  showTagForm.value = true;
  tagForm.value = tag;
};
</script>

<style lang="scss" scoped></style>
