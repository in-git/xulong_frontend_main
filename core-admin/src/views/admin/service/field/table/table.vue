<template>
  <div>
    <TableHead />
    <a-table
      v-model:selected-keys="keys"
      row-key="sizeId"
      :row-selection="{
        selectedRowKeys: keys
      }"
      :loading="table.loading"
      :data="table.data"
      :bordered="false"
      class="table-container"
      :columns="formatColumns(columns.columns, '商品字段')"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-dropdown-button
            size="mini"
            trigger="click"
            :disabled="record.disable"
            @click="edit(record.fieldId)"
          >
            <IconEdit />

            <template #content>
              <a-doption @click="del(record.fieldId)">
                <template #icon>
                  <IconDelete />
                </template>
                {{ tc["删除"] }}
              </a-doption>
            </template>
          </a-dropdown-button>
        </div>
      </template>

      <template #fieldName="{ record }">
        <span>
          {{ record.fieldName }}
        </span>
      </template>
      <template #status="{ record }">
        <IconCheck v-if="record.status === '0'" style="color: green"></IconCheck>
        <IconClose v-else style="color: red"></IconClose>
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
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

const t = translate("商品字段");
const tc = translate("公共模块");
onMounted(async () => {
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
</script>

<style lang="scss" scoped></style>
