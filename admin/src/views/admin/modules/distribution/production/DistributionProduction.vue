<template>
  <a-card
    class="production w-[300px] px-4 h-[100%]"
    :bordered="false"
    :body-style="{ padding: '0', height: '100%', overflowY: 'auto' }"
  >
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
      :pagination="false"
      :data-source="table.data"
      :loading="table.loading"
      :load-more="true"
      split
    >
      <template #renderItem="{ item }">
        <a-list-item class="p-0">
          <a-list-item-meta :title="item.goodsName">
            <template #description>
              <div class="flex items-center">
                <div>条码：{{ item.barCode }}</div>
                <a-divider type="vertical" />
                <div>会员价:{{ item.memberPrice }}</div>
              </div>
            </template>
          </a-list-item-meta>
        </a-list-item>
      </template>
    </a-list>
  </a-card>
</template>

<script setup lang="ts">
import { useQuery, useTable } from '@/hooks/table';
import { listGoods, type Goods } from '@/api/modules/data/goods';

const query = useQuery<Goods>();
const current = defineModel<string>('id');

const table = useTable();
const getProduct = async () => {
  table.value.loading = true;
  const { data } = await listGoods(query.value);
  query.value.total = data.total;
  table.value.data = data.rows;
  table.value.loading = false;
};

onMounted(() => {
  getProduct();
});

const onChange = (page: number, pageSize: number) => {
  query.value.pageSize = pageSize;
  query.value.pageNum = page;
  getProduct();
};
</script>

<style lang="scss" scoped>
.production {
  border-radius: 0;
  border: 1px solid var(--border-color);
  border-top: none;
  border-bottom: none;
  width: 360px;
}
</style>
