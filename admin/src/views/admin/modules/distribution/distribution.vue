<template>
  <a-card class="distribution" :body-style="{ height: '100%', padding: '0' }">
    <div class="flex h-[100%]">
      <DistributionTemplate></DistributionTemplate>
      <DistributionCanvas />
      <DistributionProduction />
    </div>
  </a-card>
</template>

<script setup lang="ts">
import DistributionCanvas from './canvas/DistributionCanvas.vue';
import DistributionProduction from './production/DistributionProduction.vue';
import DistributionTemplate from './template/DistributionTemplate.vue';
</script>

<style lang="scss" scoped>
.distribution {
  height: calc(100vh - 196px);
}
</style>
