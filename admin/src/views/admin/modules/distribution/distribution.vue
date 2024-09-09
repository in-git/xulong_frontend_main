<template>
  <a-card class="distribution relative" :body-style="{ height: '100%', padding: '0' }">
    <div class="flex h-[100%]">
      <DistributionTemplate></DistributionTemplate>
      <DistributionCanvas />
      <div class="flex flex-col h-[100%]">
        <a-tabs>
          <a-tab-pane key="product">
            <template #tab>
              <span>商品</span>
            </template>
            <DistributionProduction />
          </a-tab-pane>
          <a-tab-pane key="tag">
            <template #tab>
              <span>标签</span>
            </template>
            <DistributionTag />
          </a-tab-pane>
        </a-tabs>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import DistributionCanvas from './canvas/DistributionCanvas.vue';
import DistributionProduction from './production/DistributionProduction.vue';
import DistributionTag from './tag/DistributionTag.vue';
import DistributionTemplate from './template/DistributionTemplate.vue';
</script>

<style lang="scss" scoped>
.distribution {
  height: calc(100vh - 196px);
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
