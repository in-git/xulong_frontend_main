<template>
  <div>
    <TableHead />
    <a-table
      v-model:selected-keys="keys"
      :row-key="table.rowKey"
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
      <template #rawData="{ record }">
        <div v-for="item in changeOptions" :key="item.value" class="mb-4">
          {{ ts[item.label] }} <a-tag>{{ formatData(record.rawData)[item.value] || "-" }}</a-tag>
        </div>
      </template>
      <template #postData="{ record }">
        <div v-for="item in changeOptions" :key="item.value" class="mb-4">
          {{ ts[item.label] }} <a-tag>{{ formatData(record.postData)[item.value] || "-" }}</a-tag>
        </div>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import { useRoute } from "vue-router";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { resetLcdForm } from "../data/form";
import { keys, query, table } from "../data/table";
import { changeOptions } from "../data/options";
import TableHead from "./table-head/TableHead.vue";

/*  */
const ts = translate("商品信息");
const route = useRoute();
const tc = translate("公共模块");

const formatData = (json: string) => {
  return JSON.parse(json);
};

onMounted(async () => {
  const { name } = route.query;
  if (name) {
    query.value.goodsName = name as any;
  }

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
