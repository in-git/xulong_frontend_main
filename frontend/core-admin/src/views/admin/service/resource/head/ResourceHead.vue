<template>
  <div class="resource-head justify-between flex p-8">
    <div class="flex gc-4">
      <a-input
        v-model="goodsQuery.keyword"
        allow-clear
        placeholder="Please enter product name"
        @keydown.enter="loadGoods"
      ></a-input>
      <a-select placeholder="Category"> </a-select>
      <a-select placeholder="Type"> </a-select>
      <a-button type="primary" @click="loadGoods">Search</a-button>
    </div>
    <div class="flex gc-4">
      <a-button>批量同步素材</a-button>
      <a-button>Reset </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { goodsQuery, loadGoods } from "../table/data";
</script>

<style lang="scss" scoped>
.resource-head {
  background: white;
}
</style>
