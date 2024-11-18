<template>
  <div>
    <TableHead />

    <a-table
      :loading="detailData.loading"
      :data="detailData.data"
      :bordered="false"
      class="table-container"
      :columns="formatColumns(columns.columns, '下发记录')"
      :pagination="{
        total: detailQuery.total,
        pageSize: detailQuery.pageSize,
        current: detailQuery.pageNum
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

import router from "@/router";
import { lightQueueStatus } from "../../light-queue/data/options";
import columns from "../data/detail.column";
import { list } from "../group/curd";
import { triggerTypeOptions } from "../data/options";

import TableHead from "./TableHead.vue";
import { detailData, detailQuery } from "./data";

const pageChange = (page: number) => {
  detailQuery.value.pageNum = page;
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
  detailQuery.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
