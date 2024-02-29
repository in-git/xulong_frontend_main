<template>
  <div>
    <TableHead @create="create"></TableHead>
  </div>
</template>

<script setup lang="ts">
import TableHead from '@/views/components/table-head/TableHead.vue';
import { openFieldForm } from './data';

const create = () => {
  openFieldForm();
};
</script>

<style lang="scss" scoped></style>
