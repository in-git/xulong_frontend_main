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
      :columns="formatColumns(columns.columns, '闪灯记录')"
      :pagination="{
        current: query.pageNum,
        total: query.total,
        pageSize: query.pageSize
      }"
      @page-change="pageChange"
    >
      <template #operation="{ record }">
        <div class="flex gc-4 justify-center">
          <a-dropdown-button size="mini" @click="edit(record.sizeId)">
            <IconEdit />
            <template #content>
              <a-menu>
                <a-menu-item @click="del(record.sizeId)">
                  <template #icon>
                    <IconDelete />
                  </template>
                  删除
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown-button>
        </div>
      </template>

      <template #status="{ record }">
        {{
          getOptionLabel({
            options: lightQueueStatus,
            value: record.status,
            moduleName: "闪灯记录"
          })
        }}
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { formatColumns, getOptionLabel } from "@/utils/form";
import { onMounted, ref } from "vue";
import { getDictList } from "@/api/service/dict/utils";
import { DICT_ENUM } from "@/enum/dict.enum";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
// import { lightQueueStatus } from "../data/options";
import { keys, query, table } from "../data/table";
import TableHead from "./table-head/TableHead.vue";

const lightQueueStatus = ref();
const getQueueStatus = async () => {
  lightQueueStatus.value = await getDictList(DICT_ENUM.LIGHT_QUEUE_STATUS);
};
onMounted(async () => {
  getQueueStatus();
  await list();
});

const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
</script>

<style lang="scss" scoped></style>
