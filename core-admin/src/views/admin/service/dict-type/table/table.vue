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
      :columns="formatColumns(columns.columns, '字典模块')"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-size-change="pageSizeChange"
      @page-change="pageChange"
    >
      <template #dictName="{ record }">
        <a-link @click="editDictType(record.dictType)">
          {{ record.dictName }}
        </a-link>
      </template>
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
    </a-table>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/column";
import { del, edit, list, editDictType } from "../data/curd";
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

/**
 * 处理分页大小变化的函数
 * 当用户更改每页显示的条目数量时，此函数会更新 query 对象中的 pageNum 属性，然后调用 list 函数以刷新数据列表
 * @param pageSize - 用户选择的新分页大小
 */
const pageSizeChange = (pageSize: number) => {
  // 更新 query 对象中的 pageNum 属性为新的分页大小
  query.value.pageNum = pageSize;
  // 调用 list 函数，可能是为了获取或刷新数据列表
  list();
};
</script>

<style lang="scss" scoped></style>
