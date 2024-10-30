<template>
  <div>
    <a-button type="primary" class="mb-[1rem]">刷新</a-button>
    <a-table
      v-model:selected-keys="keys"
      :columns="columns.columns"
      row-key="sizeId"
      :data="table.data"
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
import { keys, table } from "../data/table";
import columns from "../data/column";
import { list } from "../data/curd";

onMounted(() => {
  list();
});
</script>

<style lang="scss" scoped></style>
