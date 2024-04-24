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
      :columns="formatColumns(columns.columns, '门店管理')"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" @click="edit(record.id)"> {{ tc["编辑"] }} </a-button>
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
import { edit, list } from "../data/curd";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

const t = translate("门店管理");
const tc = translate("公共模块");

onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
</script>

<style lang="scss" scoped></style>
