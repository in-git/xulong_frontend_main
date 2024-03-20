<template>
  <div>
    <TableHead
      @reset="loadProductData"
      title="Product List"
      @create="create"
      @reload="loadProductData"
      @search="loadProductData"
      v-model:keyword="productQuery.goodsName"
    ></TableHead>
  </div>
</template>

<script setup lang="ts">
import TableHead from '@/views/components/table-head/TableHead.vue';
import { resetProductForm, showProductForm } from '../form/data';
import { loadProductData, productQuery } from '../table/data';

const create = () => {
  resetProductForm();
  showProductForm();
};
</script>

<style lang="scss" scoped></style>
