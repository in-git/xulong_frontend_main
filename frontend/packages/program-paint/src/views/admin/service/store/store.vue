<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button type="primary">{{ tc["新增"] }}</a-button>
      </div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="id"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #imgSrc="{ rowIndex, record }">
        <a-image :src="record.imgSrc" width="100" height="45"></a-image>
      </template>
      <template #bindMode="{ rowIndex, record }">
        <a-switch v-model:model-value="record.bindMode"></a-switch>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./data";
import { Tag } from "@/api/service/priceTag/types";
import { Message } from "@arco-design/web-vue";
import { listStore, delStore } from "@/api/service/store/store";
import translate, { useTranslateTable } from "@/hook/useTranslate";

const { tableConfig, rowSelection, selectedKeys, comTableConfig, initColums } =
  useTableConfig(columns);
const tableData = ref([] as Array<Tag>);
const t = translate("基站管理");
const tc = translate("公共模块");
const watchColumn = useTranslateTable("门店管理", columns);

function getList() {
  listStore({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
    console.log(res.rows);

    tableConfig.value.total = res.total;
  });
}
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}
async function delByIds() {
  const result = await delStore(selectedKeys.value);
  if (result.code === 200) {
    Message.success("操作成功");
    getList();
  }
}
</script>

<style lang="scss" scoped></style>
