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
      :columns="formatColumns(columns.columns, '变价记录')"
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

      <template #rawData="{ record }">
        <a-button type="text" @click="setRawData(record)">
          <IconEye />
        </a-button>
      </template>

      <template #postData="{ record }">
        <a-button type="text" @click="setPostData(record)">
          <IconEye />
        </a-button>
      </template>
    </a-table>

    <a-modal v-model:visible="rowDataModal" :title="t['原始数据']">
      <RawData :data="rawData"></RawData>
    </a-modal>

    <a-modal v-model:visible="postModal" :title="t['提交数据']">
      <PostDataVue :data="postData"></PostDataVue>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { GoodsRecord } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { onMounted, ref } from "vue";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";
import PostDataVue from "./views/PostData.vue";
import RawData from "./views/RawData.vue";

const rawData = ref();
const rowDataModal = ref(false);

/*  */

const postData = ref();
const postModal = ref();
const tc = translate("公共模块");
const t = translate("变价记录");

const setRawData = (record: GoodsRecord) => {
  rawData.value = JSON.parse(record.rawData);
  rowDataModal.value = true;
};

const setPostData = (record: GoodsRecord) => {
  postData.value = JSON.parse(record.postData);
  postModal.value = true;
};
onMounted(async () => {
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
