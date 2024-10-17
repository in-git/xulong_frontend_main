<template>
  <div>
    <a-button type="primary" class="mb-[1rem]">刷新</a-button>
    <a-table
      v-model:selected-keys="keys"
      :columns="columns.columns"
      row-key="sizeId"
      :row-selection="{
        selectedRowKeys: keys
      }"
      :scroll="{
        x: '110%'
      }"
    ></a-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { keys } from "../data/table";
import columns from "../data/column";
import { groupQueue } from "../data/curd";

onMounted(() => {
  groupQueue();
});
</script>

<style lang="scss" scoped></style>
