<template>
  <div>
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
      class="table-container"
      :columns="formatColumns(columns.columns)"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-dropdown-button trigger="click" size="mini" @click="edit(record.mediaId)">
            编辑

            <template #content>
              <a-doption @click="dispatch(record.mediaId)">
                <template #icon>
                  <IconSend />
                </template>
                下发
              </a-doption>
              <a-doption @click="del(record.mediaId)">
                <template #icon>
                  <IconDelete />
                </template>
                删除
              </a-doption>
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
import { del, dispatch, edit, list } from "../data/curd";
import { keys, table } from "../data/table";
import TableHead from "./TableHead.vue";

onMounted(async () => {
  await list();
});
</script>

<style lang="scss" scoped></style>
