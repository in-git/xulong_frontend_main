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
      :columns="formatColumns(columns, '变价记录')"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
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
      <!-- 
     <a-descriptions-item :label="t['零售价']">
        {{ data.retailPrice }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['会员价']">
        {{ data.memberPrice }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['促销价']">
        {{ data.salePrice }}
      </a-descriptions-item>
 -->
      <template #rawData="{ record }">
        <div v-for="item in changeOptions" :key="item.value" class="mb-4">
          {{ ts[item.label] }} <a-tag>{{ getPostData(record.rawData)[item.value] || "-" }}</a-tag>
        </div>
      </template>
      <template #postData="{ record }">
        <div v-for="item in changeOptions" :key="item.value" class="mb-4">
          {{ ts[item.label] }} <a-tag>{{ getPostData(record.postData)[item.value] || "-" }}</a-tag>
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
import { del, edit, list } from "../data/curd";
import { resetLcdForm } from "../data/form";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

const changeOptions = [
  {
    label: "零售价",
    value: "retailPrice"
  },
  {
    label: "会员价",
    value: "memberPrice"
  },
  {
    label: "促销价",
    value: "salePrice"
  }
];
/*  */
const ts = translate("商品信息");

const tc = translate("公共模块");
const t = translate("变价记录");

const getPostData = (json: string) => {
  return JSON.parse(json);
};
onMounted(async () => {
  resetLcdForm();
  await list();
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
