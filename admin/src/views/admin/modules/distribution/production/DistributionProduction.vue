<template>
  <a-card class="production w-[300px] px-4 flex-1" :bordered="false" :body-style="{ padding: '0' }">
    <DistributionHead title="商品" v-model:query="query" @on-change="onChange"></DistributionHead>
  </a-card>
</template>

<script setup lang="ts">
import { useQuery } from '@/hooks/table';
import DistributionHead from '../components/DistributionHead.vue';

const query = useQuery();

const onChange = () => {};
</script>

<style lang="scss" scoped>
.production {
  border-radius: 0;
  border: 1px solid var(--border-color);
  border-top: none;
  border-bottom: none;
  min-width: 300px;
}
</style>
