<template>
  <div>
    <div class="flex justify-between mb-[1rem]">
      <a-button type="primary" @click="list">{{ tc["刷新"] }}</a-button>
      <ExportButton @change="exportFile"></ExportButton>
    </div>
    <a-table
      v-model:selected-keys="keys"
      :columns="formatColumns(columns.columns, '下发记录')"
      row-key="batchName"
      @row-click="getDetail"
      :data="table.data"
      :row-selection="{
        selectedRowKeys: keys
      }"
      :pagination="{
        total: query.total,
        pageSize: query.pageSize,
        pageNum: query.pageNum
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #data="{ record }">
        <div class="flex gap-4 justify-center">
          {{ record.timeout }} | {{ record.suc }} | {{ record.wait }}
        </div>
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
      <template #operation>
        <a-button shape="circle">
          <IconEye />
        </a-button>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { keys, query, table } from "./table";
import columns from "../data/group.column";
import { getDetail, list } from "./curd";
import { formatColumns, getOptionLabel } from "@/utils/form";
import { triggerTypeOptions } from "../data/options";
import { IconEye } from "@arco-design/web-vue/es/icon";
import { ITime } from "@/data/system/selection";
import { exportQueue } from "@/api/service/lcd-queue/lcdQueue";

const tc = translate("公共模块");
onMounted(() => {
  list();
});
const exportFile = (data: ITime) => {
  exportQueue(data);
};
const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};

const pageSizeChange = (pageSize: number) => {
  query.value.pageSize = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
