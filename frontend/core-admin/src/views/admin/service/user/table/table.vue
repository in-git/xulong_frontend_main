<template>
  <div>
    <TableHead />
    <a-table
      v-model:selected-keys="keys"
      :row-key="tableData.rowKey"
      :row-selection="{
        selectedRowKeys: keys
      }"
      :loading="tableData.loading"
      :data="tableData.data"
      :bordered="false"
      class="table-container"
      :columns="formatColumns(columns.columns, '用户管理')"
      :pagination="{
        current: userQuery.pageNum,
        total: userQuery.total,
        pageSize: userQuery.pageSize
      }"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-dropdown-button size="mini" @click="editUser(record.userId)">
            <IconEdit />
            <template #content>
              <a-menu>
                <a-menu-item @click="del(record.userId)">
                  <template #icon>
                    <IconDelete />
                  </template>
                  {{ tc["删除"] }}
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
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/column";
import { del, editUser, fetchListUser } from "../data/curd";
import { keys, tableData, userQuery } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

const t = translate("用户管理");
const tc = translate("公共模块");
onMounted(async () => {
  await fetchListUser();
});

const pageChange = (page: number) => {
  userQuery.value.pageNum = page;
  fetchListUser();
};
</script>

<style lang="scss" scoped></style>
