<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button type="primary">新增</a-button>
        <a-button type="outline" @click="updateAll">更新</a-button>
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
      row-key="tagId"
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
        <a-switch disabled v-model:model-value="record.bindMode"></a-switch>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns } from "./columns";
import { Tag } from "@/api/service/priceTag/types";
import { listPriceTag, delPriceTag } from "@/api/service/priceTag/priceTag";
import { Message } from "@arco-design/web-vue";
import { useTranslateTable } from "@/hook/useTranslate";

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<Tag>);
const watchColumn = useTranslateTable("价签管理", columns);
function getList() {
  listPriceTag({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
    tableConfig.value.total = res.total;
    console.log(res);
  });
}
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}
function updateAll() {}
async function delByIds() {
  const result = await delPriceTag(selectedKeys.value);
  if (result.code === 200) {
    Message.success("操作成功");
    getList();
  }
}
</script>

<style lang="scss" scoped></style>
