<template>
  <a-card class="distribution relative" :body-style="{ height: '100%', padding: '0' }">
    <div class="flex h-[100%]">
      <DistributionTemplate></DistributionTemplate>
      <div class="flex flex-col gap-4">
        <DistributionProduction />
        <DistributionTag />
      </div>
      <DistributionCanvas />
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
:deep(.ant-card) {
  box-shadow: none;
  border-radius: 0;
  overflow: hidden;
}
</style>
