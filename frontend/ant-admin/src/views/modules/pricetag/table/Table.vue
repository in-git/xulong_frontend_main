<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="tableData"
      :columns="computedColumns"
      :scroll="{ x: 2000 }"
      :loading="loading"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import { listPriceTag } from '@/api/modules/tag/tag';
import type { Tag } from '@/api/modules/tag/types';
import { pageStore } from '@/store/page/utils';
import { columns } from './data';

const loading = ref(true);
const page = pageStore();
const tableData = ref<Tag[]>();

onMounted(async () => {
  loading.value = true;
  const { data } = await listPriceTag();
  tableData.value = data.rows;
  loading.value = false;
});

const computedColumns = computed(() => {
  return columns;
});
</script>

<style lang="scss" scoped></style>
