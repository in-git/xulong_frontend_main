<template>
  <div class="tag px-4 flex-1">
    <DistributionHead title="标签" v-model:query="query" @on-change="onChange"></DistributionHead>
  </div>
</template>

<script setup lang="ts">
import { useQuery } from '@/hooks/table';
import DistributionHead from '../components/DistributionHead.vue';

const query = useQuery();

const onChange = () => {};
</script>

<style lang="scss" scoped>
.tag {
  min-width: 300px;
}
</style>
