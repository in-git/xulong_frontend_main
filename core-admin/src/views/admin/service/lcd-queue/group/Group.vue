<template>
  <div>
    <a-button type="primary" class="mb-[1rem]" @click="list">{{ tc["刷新"] }}</a-button>
    <a-table
      v-model:selected-keys="keys"
      :columns="formatColumns(columns.columns, '下发记录')"
      row-key="batchName"
      @row-click="getDetail"
      :data="table.data"
      :row-selection="{
        selectedRowKeys: keys
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #data="{ record }">
        <div class="flex gap-4 justify-center">
          {{ record.timeout }} | {{ record.suc }} | {{ record.wait }}
        </div>
      </template>
      <template #operation>
        <a-button>详情</a-button>
      </template>
      <template #triggerDesc="{ record }">
        {{
          getOptionLabel({
            options: triggerTypeOptions,
            value: record.triggerType,
            moduleName: "下发记录"
          })
        }}</template
      >
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { keys, query, table } from "./table";
import columns from "../data/group.column";
import { getDetail, list } from "./curd";
import { formatColumns, getOptionLabel } from "@/utils/form";
import { triggerTypeOptions } from "../data/options";

const tc = translate("公共模块");
onMounted(() => {
  list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};

const pageSizeChange = (pageSize: number) => {
  query.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
