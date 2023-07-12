<template>
  <div class="px-16 flex gr-8 w-100 gc-4">
    <BaseConfig class="flex-1 h-100"></BaseConfig>
    <SelectGoods class="flex-1"/>
  </div>
</template>

<script setup lang="ts">
import BaseConfig from "./new-scheduled/BaseConfig.vue";
import SelectGoods from "./new-scheduled/SelectGoods.vue";
</script>

<style lang="scss" scoped>
.title {
  width: fit-content;
}
.week {
  display: flex;
  gap: 8px;
  div {
    width: fit-content;
    padding: 8px 12px;
    background-color: red;
    color: white;
  }
}
.change-title {
  background-color: red;
  color: white;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 40px;
}
</style>
