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
      <template #change="{ record }">
        <div v-if="getPostData(record.postData).retailPrice">
          {{ ts["零售价"] }} <a-tag>{{ getPostData(record.postData).retailPrice }}</a-tag>
        </div>
        <div v-if="getPostData(record.postData).memberPrice" class="my-8">
          {{ ts["会员价"] }} <a-tag>{{ getPostData(record.postData).memberPrice }}</a-tag>
        </div>
        <div v-if="getPostData(record.postData).salePrice" class="my-8">
          {{ ts["促销价"] }} <a-tag>{{ getPostData(record.postData).salePrice }}</a-tag>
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
