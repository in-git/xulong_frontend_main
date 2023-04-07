<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button type="primary">新增</a-button>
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
      row-key="goodsId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
    </a-table>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./columns";
import { Message } from "@arco-design/web-vue";
import { delGoods, listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { useTranslateTable } from "@/hook/useTranslate";
const watchColumn = useTranslateTable("商品信息", columns);

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig([]);
const tableData = ref([] as Array<Goods>);

function getList() {
  listGoods({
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

async function delByIds() {
  const result = await delGoods(selectedKeys.value);
  if (result.code === 200) {
    Message.success("操作成功");
    getList();
  }
}
</script>

<style lang="scss" scoped></style>
