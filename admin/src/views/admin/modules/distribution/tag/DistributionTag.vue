<template>
  <div class="tag px-4 flex-1">
    <a-input-search placeholder="请输入关键字" class="mt-4" allow-clear></a-input-search>
    <div class="my-4">
      <a-pagination
        v-model:current="query.pageNum"
        :page-size="query.pageSize"
        :total="query.total"
        size="small"
        @change="onChange"
        responsive
        showLessItems
        showQuickJumper
      ></a-pagination>
    </div>
    <a-list
      size="small"
      :data-source="table.data"
      :loading="table.loading"
      :load-more="true"
      :pagination="false"
    >
      <template #renderItem="{ item }">
        <a-list-item class="p-0">
          <a-list-item-meta :title="item.tagCode">
            <template #description>
              {{ item.resolutionWidth }}x {{ item.resolutionHeight }}
            </template>
          </a-list-item-meta>
        </a-list-item>
      </template>
    </a-list>
  </div>
</template>

<script setup lang="ts">
import { useQuery, useTable } from '@/hooks/table';
import { listPriceTag, type ITag } from '@/api/modules/esl/priceTag';

const query = useQuery();
const table = useTable<ITag>();
const getTags = async () => {
  table.value.loading = true;
  const { data } = await listPriceTag(query.value);
  query.value.total = data.total;
  table.value.data = data.rows;
  table.value.loading = false;
};

const onChange = (page: number, pageSize: number) => {
  query.value.pageSize = pageSize;
  query.value.pageNum = page;
  getTags();
};

onMounted(() => {
  getTags();
});
</script>

<style lang="scss" scoped>
.tag {
  width: 360px;
}
</style>
