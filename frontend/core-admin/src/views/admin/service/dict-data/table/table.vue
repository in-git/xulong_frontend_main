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
      :columns="formatColumns(columns.columns)"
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
          <a-dropdown-button size="mini" @click="edit(record)">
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
import { keys, query, table } from "../data/table";
import TableHead from "./TableHead.vue";
import { currentDictType, form } from "../data/form";

const tc = translate("公共模块");
const route = useRoute();
const { dictType } = route.query;

onMounted(async () => {
  if (dictType) {
    query.value.dictType = dictType;

    currentDictType.value = `${dictType}`;
    await list();
  }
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
