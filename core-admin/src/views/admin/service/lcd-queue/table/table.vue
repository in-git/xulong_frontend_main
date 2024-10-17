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
      :columns="formatColumns(columns.columns, '下发记录')"
      :pagination="{
        total: query.total,
        pageSize: query.pageSize,
        current: query.pageNum
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #triggerType="{ record }">
        {{
          getOptionLabel({
            options: triggerTypeOptions,
            value: record.triggerType,
            moduleName: "下发记录"
          })
        }}
      </template>
      <template #status="{ record }">
        {{
          getOptionLabel({
            options: lightQueueStatus,
            value: record.status,
            moduleName: "下发记录"
          })
        }}
      </template>
      <template #goodsName="{ record }">
        <a-link @click="detail(record.goodsName)">
          {{ record.goodsName }}
        </a-link>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { formatColumns, getOptionLabel } from "@/utils/form";
import { onMounted } from "vue";
import router from "@/router";
import { lightQueueStatus } from "../../light-queue/data/options";
import columns from "../data/column";
import { list } from "../data/curd";
import { triggerTypeOptions } from "../data/options";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
const detail = (name: string) => {
  router.push({
    path: `/price-change-record`,
    query: {
      name
    }
  });
};
const pageSizeChange = (pageSize: number) => {
  query.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
