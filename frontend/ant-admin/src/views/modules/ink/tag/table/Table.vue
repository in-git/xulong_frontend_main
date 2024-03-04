<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tagData"
      :columns="
        findColumnByName('tag')?.selected ||
        tagColumns.filter(e => {
          e.align = 'center';
          e.ellipsis = true;
          e.key = `${e.dataIndex}`;
          return e.default;
        })
      "
      :scroll="{ x: '100%', y: page.$state.pagination.height }"
      :loading="tableLoading"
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
        selectedRowKeys: tagKeys,
        onChange,
      }"
      rowKey="tagCode"
    >
      <template #bodyCell="{ column, text, record }">
        <!-- optional -->
        <template v-if="column.key === 'optional'">
          <a-dropdown trigger="click">
            <a @click.prevent>
              More
              <EllipsisOutlined />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item
                  v-for="(item, key) in tagMenus"
                  :key="key"
                  @click="item.action(record as Tag)"
                >
                  <template #icon>
                    <component :is="item.icon"></component>
                  </template>
                  {{ item.title }}
                </a-menu-item>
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
        <template v-if="column.key === 'soc'">
          <a-progress :percent="record.soc" size="small" :steps="20" />
        </template>
        <!-- <template v-if="column.key === 'tagCode'">
          <a-typography-paragraph
            copyable
            ellipsis
            :content="record.tagCode"
          ></a-typography-paragraph>
        </template> -->
        <template v-if="column.key === 'rssi'">
          <a-progress :percent="record.rssi" size="small" :steps="20" />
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
import type { Tag } from '@/api/modules/ink/tag/types';
import failure from '@/assets/failure.png';
import { openWin } from '@/data/config/window';
import { deviceColorOptions } from '@/data/options/management';
import { getLabel } from '@/data/options/utils';
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type { Key } from 'ant-design-vue/es/_util/type';
import type { TablePaginationConfig } from 'ant-design-vue/es/table/Table';
import type { FilterValue, SorterResult } from 'ant-design-vue/es/table/interface';
import TagForm from '../form/TagForm.vue';
import { tagForm } from '../form/data';
import { loadTagData, tagColumns, tagData, tagKeys, tagMenus, tagQuery } from './data';

const page = pageStore();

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
  loadTagData();
};

onMounted(() => {
  loadTagData();
});

const onChange = (keys: Key[]) => {
  tagKeys.value = keys;
};

const edit = (tag: Tag) => {
  tagForm.value = tag;
  openWin({
    component: markRaw(TagForm),
    title: 'Edit Tag',
  });
};
</script>

<style lang="scss" scoped></style>
@/api/modules/ink/tag/types
