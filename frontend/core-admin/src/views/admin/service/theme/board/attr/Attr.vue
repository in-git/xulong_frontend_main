<template>
  <div class="attr">
    <Position></Position>
    <a-card title="选择商品" class="mt-8">
      <a-table></a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import Position from "./position/Position.vue";
</script>

<style lang="scss" scoped>
.attr {
  width: 300px;
}

:deep(.arco-card-body) {
}
</style>
