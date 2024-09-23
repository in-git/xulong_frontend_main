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
      :columns="formatColumns(columns.columns, '公共模块')"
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
          <a-button size="mini" @click="draw(record[table.rowKey])">{{ tc["绘制"] }}</a-button>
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
      <template #imgSrc="{ record }">
        <img :src="`${record.imgSrc}?=${nanoid()}`" height="60" />
      </template>
      <template #major="{ record }">
        <Major :major="record.major"></Major>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { nanoid } from "nanoid";
import { onMounted } from "vue";
import router from "@/router";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { keys, query, table } from "../data/table";
import TableHead from "./TableHead.vue";

const tc = translate("公共模块");
onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};

const draw = (id: string) => {
  router.push({
    path: "/paint",
    query: {
      lcd: "1",
      id
    }
  });
};
const pageSizeChange = (pageSize: number) => {
  query.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
