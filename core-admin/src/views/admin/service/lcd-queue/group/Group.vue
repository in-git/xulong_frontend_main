<template>
  <div>
    <div class="flex justify-between mb-[1rem]">
      <a-form :layout="'inline'" :model="{}">
        <a-form-item :label="t['门店名称']">
          <a-input v-model="query.storeName" :placeholder="t['请输入门店名称']"></a-input>
        </a-form-item>
        <a-form-item :label="t['账号名称']">
          <a-input v-model="query.username" :placeholder="t['请输入账号名称']"></a-input>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" :disabled="table.loading" @click="list">
            {{ tc["搜索"] }}
          </a-button>
        </a-form-item>
      </a-form>
      <div class="flex gap-2">
        <a-dropdown>
          <a-button type="text">
            {{ tq["按时间补发"] }}
            <IconDown />
          </a-button>
          <template #content>
            <a-doption
              v-for="(item, key) in reissueTimeList"
              :key="key"
              @click="reissueWithTime(item.value)"
            >
              {{ tq[item.label] }}
            </a-doption>
          </template>
        </a-dropdown>
        <ExportButton @change="exportFile"></ExportButton>
      </div>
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
      :loading="table.loading"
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
        }}
      </template>
      <template #operation>
        <a-button shape="circle">
          <IconEye />
        </a-button>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { exportQueue, reissueQueue } from "@/api/service/lcd-queue/lcdQueue";
import { ITime, reissueTimeList } from "@/data/options/selection";
import { getOptionLabel } from "@/utils/form";
import { Message } from "@arco-design/web-vue";
import { IconEye } from "@arco-design/web-vue/es/icon";
import columns from "../data/group.column";
import { triggerTypeOptions } from "../data/options";
import { getDetail, list } from "./curd";
import { keys, query, table } from "./table";

const tc = translate("公共模块");
const t = translate("下发记录");
const tq = translate("下发队列");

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

const reissueWithTime = async (time: ITime) => {
  const { msg } = await reissueQueue(time);
  Message.info(msg);
};
</script>

<style lang="scss" scoped></style>
