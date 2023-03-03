<template>
  <div class="search-template">
    <div class="flex">
      <input v-model="keyword" type="text" placeholder="输入关键字" />
      <x-icon name="search" pointer bg></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";

const keyword = ref();
</script>

<style lang="scss" scoped>
.search-template {
  width: 100px;
  top: 0;
  right: -100%;
  border-radius: 2px;
  border: 1px solid #eee;
  input {
    width: 100%;
    line-height: 24px;
  }
}
</style>
