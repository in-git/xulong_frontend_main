<template>
  <div>
    <div class="flex justify-between mb-[1rem]">
      <a-form :layout="'inline'">
        <a-form-item label="门店名称">
          <a-input v-model="query.storeName" placeholder="请输入门店名称"></a-input>
        </a-form-item>
        <a-form-item label="账号名称">
          <a-input v-model="query.account" placeholder="请输入账号名称"></a-input>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="list">{{ tc["搜索"] }}</a-button>
        </a-form-item>
      </a-form>
      <ExportButton @change="exportFile"></ExportButton>
    </div>
    <a-table
      v-model:selected-keys="keys"
      :columns="translateColumns(columns.columns, '下发记录')"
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
import { exportQueue } from "@/api/service/lcd-queue/lcdQueue";
import { ITime } from "@/data/options/selection";
import { getOptionLabel } from "@/utils/form";
import { IconEye } from "@arco-design/web-vue/es/icon";
import columns from "../data/group.column";
import { triggerTypeOptions } from "../data/options";
import { getDetail, list } from "./curd";
import { keys, query, table } from "./table";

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
