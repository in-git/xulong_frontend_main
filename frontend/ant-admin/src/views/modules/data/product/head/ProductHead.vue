<template>
  <div>
    <TableHead title="Product List" @create="create" @reload="loadProductData"></TableHead>
  </div>
</template>

<script setup lang="ts">
import TableHead from '@/views/components/table-head/TableHead.vue';
import { resetProductForm, showProductForm } from '../form/data';
import { loadProductData } from '../table/data';
const create = () => {
  resetProductForm();
  showProductForm();
};
</script>

<style lang="scss" scoped></style>
