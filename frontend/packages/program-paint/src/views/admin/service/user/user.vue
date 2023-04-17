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
      row-key="userId"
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
import { useTranslateTable } from "@/hook/useTranslate";
import { listUser } from "@/api/service/user/user";
import { User } from "@/api/service/user/types";
const watchColumn = useTranslateTable("用户管理", columns);
const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<User>);

function getList() {
  listUser({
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
  console.log("de-");
}
</script>

<style lang="scss" scoped></style>
