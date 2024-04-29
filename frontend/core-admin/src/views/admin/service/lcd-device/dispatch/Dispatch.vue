<template>
  <div class="h-100 flex gc-12 dispatch">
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
  height: calc(100%);
  overflow: hidden;
  position: relative;
}
</style>
