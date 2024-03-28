<template>
  <div class="table-head">
    <h3 class="mb-12">资源管理器</h3>

    <div class="flex gc-4">
      <a-button type="primary">
        <IconPlus />
      </a-button>
      <a-button @click="getLibraryList">
        <IconRefresh />
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getLibraryList } from "../data/curd";
</script>

<style lang="scss" scoped>
.table-head {
  border-bottom: 1px solid #ddd;
  padding-bottom: 12px;
}
</style>
