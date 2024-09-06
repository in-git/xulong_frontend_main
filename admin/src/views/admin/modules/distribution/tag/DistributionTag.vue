<template>
  <div class="tag px-4 flex-1">
    <DistributionHead title="标签" v-model:query="query" @on-change="onChange"></DistributionHead>
    <a-list size="small" :data-source="table.data" :loading="table.loading" :load-more="true">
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
import DistributionHead from '../components/DistributionHead.vue';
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

const onChange = () => {};

onMounted(() => {
  getTags();
});
</script>

<style lang="scss" scoped>
.tag {
  min-width: 240px;
  border-top: 1px solid var(--border-color);
}
</style>
