<template>
  <div class="h-full flex gap-3 dispatch">
    <Templates></Templates>
    <Preview></Preview>
    <Product></Product>
  </div>
</template>

<script setup lang="ts">
import Preview from "./preview/Preview.vue";
import Product from "./product/Product.vue";
import Templates from "./templates/Templates.vue";
</script>

<style lang="scss" scoped>
.dispatch {
  overflow: hidden;
  position: relative;
  flex: 1;
  padding: 8px;
}
</style>
