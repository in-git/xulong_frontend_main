<template>
  <div class="review-table">
    <TableHead />
    <SystemTable
      v-model:selectedKeys="reviewKeys"
      v-model:query="reviewQuery"
      :columns="formatColumns(columns)"
      :table="reviewData"
      :reload="getLibraryList"
    >
      <template #optional>
        <a-button size="mini" type="text">审核</a-button>
      </template>
    </SystemTable>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from "@/utils/form";
import SystemTable from "@/views/admin/components/SystemTable.vue";
import { onMounted } from "vue";
import columns from "../data/columns";
import { getLibraryList } from "../data/curd";
import { reviewData, reviewKeys, reviewQuery } from "../data/data";
import TableHead from "./TableHead.vue";

onMounted(() => {
  getLibraryList();
});
</script>

<style lang="scss" scoped></style>
