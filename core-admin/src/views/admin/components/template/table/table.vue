<template>
  <div>
    <TableHead />
    <a-table
      v-model:selected-keys="table"
      :row-key="table.rowKey"
      :row-selection="{
        selectedRowKeys: table.keys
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
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gap-2 justify-center">
          <a-dropdown-button size="mini" @click="edit(record[table.rowKey])">
            <IconEdit />

            <template #content>
              <a-doption @click="del(record[table.rowKey])">
                <template #icon>
                  <IconDelete />
                </template>
                {{ tc["删除"] }}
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
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
// import { keys, query, table } from "../data/table";
import TableHead from "./TableHead.vue";
import { IQuery, TableConfig } from "@/interface/http/IAxios";
const props = defineProps<{
  query: IQuery;
  table: TableConfig;
}>();
const tc = translate("公共模块");
onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  props.query.pageNum = page;
  list();
};
const pageSizeChange = (pageSize: number) => {
  props.query.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
