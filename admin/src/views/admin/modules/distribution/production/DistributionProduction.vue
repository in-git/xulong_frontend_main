<template>
  <a-card class="production w-[300px] px-4 flex-1" :bordered="false" :body-style="{ padding: '0' }">
    <DistributionHead title="商品" v-model:query="query" @on-change="onChange"></DistributionHead>
    <a-list size="small" :data-source="table.data" :loading="table.loading" :load-more="true">
      <template #renderItem="{ item }">
        <a-list-item class="p-0">
          <a-list-item-meta :description="item.goodsName"></a-list-item-meta>
        </a-list-item>
      </template>
    </a-list>
  </a-card>
</template>

<script setup lang="ts">
import { useQuery, useTable } from '@/hooks/table';
import DistributionHead from '../components/DistributionHead.vue';
import { listGoods } from '@/api/modules/data/goods';

const query = useQuery();
const table = useTable();
const getProduct = async () => {
  table.value.loading = true;
  const { data } = await listGoods(query.value);
  console.log(data);

  query.value.total = data.total;
  table.value.data = data.rows;
  table.value.loading = false;
};

onMounted(() => {
  getProduct();
});

const onChange = () => {};
</script>

<style lang="scss" scoped>
.production {
  border-radius: 0;
  border: 1px solid var(--border-color);
  border-top: none;
  border-bottom: none;
  min-width: 240px;
}
</style>
