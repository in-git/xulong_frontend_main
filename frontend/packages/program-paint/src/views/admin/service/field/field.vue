<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div></div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="initColums()"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="fieldId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #isDel="{ index, record }">
        <a-switch
          :model-value="record.isDel === 'Y'"
          :disabled="true"
        ></a-switch>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { QueueItem } from "@/api/service/sendqueue/types";
import useTableConfig from "@/hook/useTableConfig";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns } from "./columns";
import { delField, listField } from "@/api/service/field/field";

const { tableConfig, rowSelection, selectedKeys, comTableConfig, initColums } =
  useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);

function getList() {
  listField({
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

function delByIds() {
  delField(selectedKeys.value).then((res) => {
    if (res.code === 200) {
      success();
    }
  });
}

function success() {
  Message.success("成功删除");
  getList();
}
</script>

<style lang="scss" scoped></style>
