<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tableData"
      :columns="computedColumns"
      :scroll="{ x: 2000, y: 700 }"
      :loading="loading"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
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
          <div class="flex gc-4 justify-center">
            <a-button>下发</a-button>
            <a-button>记录</a-button>
            <a-button>编辑</a-button>
          </div>
        </template>
        <!-- image -->
        <template v-if="column.key === 'imgSrc'">
          <div class="flex gc-4 justify-center">
            <a-image :src="record.imgSrc" :fallback="failure"></a-image>
          </div>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import type { IQuery } from '@/api/config/types';
import { listPriceTag } from '@/api/modules/tag/tag';
import type { Tag } from '@/api/modules/tag/types';
import failure from '@/assets/failure.png';
import { pageStore } from '@/store/page/utils';
import type { Key } from 'ant-design-vue/es/_util/type';
import { columns } from './data';

const loading = ref(true);
const page = pageStore();
const tableData = ref<Tag[]>();
const selectedRowKeys = ref<Key[]>([]);

const query = ref<IQuery>({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  isAsc: 'asc',
  // 4 represents location.
  mType: [0, 1, 2, 3, 4, 5],
  orderByColumn: 'tag_code',
  keyword: '',
  scope: 3,
});

onMounted(async () => {
  loading.value = true;
  const { data } = await listPriceTag(query.value);
  tableData.value = data.rows;
  query.value.total = data.total;
  loading.value = false;
});

const onChange = (keys: Key[]) => {
  selectedRowKeys.value = keys;
};

const computedColumns = computed(() => {
  return columns.map(e => {
    e.ellipsis = true;
    return e;
  });
});
</script>

<style lang="scss" scoped></style>
