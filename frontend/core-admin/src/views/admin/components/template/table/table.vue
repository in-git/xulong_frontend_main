<template>
  <div>
    <TableHead />
    <a-table
      v-model:selected-keys="keys"
      :row-key="table.rowKey"
      :row-selection="{
        selectedRowKeys: keys
      }"
      :loading="table.loading"
      :data="table.data"
      :bordered="false"
      class="table-container"
      :columns="formatColumns(columns.columns)"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-dropdown-button size="mini" @click="edit(record[table.rowKey])">
            <IconEdit />

            <template #content>
              <a-menu>
                <a-menu-item @click="del(record[table.rowKey])">
                  <template #icon>
                    <IconDelete />
                  </template>
                  删除
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown-button>
        </div>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
</script>

<style lang="scss" scoped></style>
