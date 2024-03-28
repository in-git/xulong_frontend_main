<template>
  <div class="table-head">
    <h3 class="mb-12">审核模块</h3>

    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button @click="getLibraryList">
          <IconRefresh />
        </a-button>
        <a-input-search
          v-model="reviewQuery.name"
          search-button
          allow-clear
          placeholder="Please enter name"
          @keydown.enter="getLibraryList"
          @search="getLibraryList"
          @clear="getLibraryList"
        ></a-input-search>
      </div>
      <div>
        <InDelete :disabled="reviewKeys.length < 1" @ok="delLibrary"></InDelete>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import InDelete from "@/views/admin/components/InDelete.vue";
import { delLibrary, getLibraryList } from "../data/curd";
import { reviewKeys, reviewQuery } from "../data/data";
</script>

<style lang="scss" scoped>
.table-head {
  border-bottom: 1px solid #ddd;
  padding-bottom: 12px;
}
</style>
