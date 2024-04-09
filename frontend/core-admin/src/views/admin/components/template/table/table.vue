<template>
  <div class="table-container">
    <a-card
      :bordered="false"
      :body-style="{ padding: '0 12px' }"
      :header-style="{ padding: '0 12px' }"
    >
      <template #title> 查询表格 </template>
      <TableHead />
      <a-table
        v-model:selected-keys="keys"
        row-key="sizeId"
        :row-selection="{
          selectedRowKeys: keys
        }"
        :loading="table.loading"
        :data="table.data"
        :bordered="false"
        :columns="formatColumns(columns.columns)"
      >
        <template #operation="{ record }">
          <div class="flex gc-4 justify-center">
            <a-dropdown-button size="mini" @click="edit(record.sizeId)">
              <IconEdit />

              <template #content>
                <a-menu>
                  <a-menu-item @click="del(record.sizeId)">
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
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { keys, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

onMounted(async () => {
  await list();
});
</script>

<style lang="scss" scoped>
.table-container {
  height: 100%;
  background-color: white;
  padding: 12px;
  ::v-deep(.arco-card-header) {
    border: none;
  }
}
</style>
