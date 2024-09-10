<template>
  <a-card class="distribution relative" :body-style="{ height: '100%', padding: '0' }">
    <div class="flex h-[100%]">
      <DistributionTemplate></DistributionTemplate>
      <DistributionCanvas />
      <div class="flex flex-col h-[100%] overflow-y-auto w-[300px]">
        <div class="p-2">
          <a-segmented :options="options" v-model:value="current"></a-segmented>
        </div>

        <ProductSelector v-if="current === 'product'"></ProductSelector>
        <TagSelector v-else-if="current === 'tag'"></TagSelector>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import DistributionCanvas from './canvas/DistributionCanvas.vue';
import DistributionTemplate from './template/DistributionTemplate.vue';

const current = ref('product');
const options = [
  {
    label: '选择商品',
    value: 'product',
  },
  {
    label: '选择标签',
    value: 'tag',
  },
];
</script>

<style lang="scss" scoped>
.distribution {
  height: calc(100vh - 156px);
}

:deep(.ant-tabs, .ant-tabs-content, .ant-tabs-content-holder) {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
}
:deep(.ant-card) {
  box-shadow: none;
  border-radius: 0;
  overflow: hidden;
}
</style>
