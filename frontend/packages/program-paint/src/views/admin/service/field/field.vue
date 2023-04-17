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
      :columns="watchColumn"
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
      <template #status="{ index, record }">
        <a-tag>{{ getStatus(record.status) }}</a-tag>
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
import { useTranslateTable } from "@/hook/useTranslate";
const watchColumn = useTranslateTable("商品字段", columns);
const { tableConfig, rowSelection, selectedKeys, comTableConfig, initColums } =
  useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);

function getList() {
  listField({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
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
/**
 * todo: 获取状态
 *
 * */
const getStatus = (num: number) => {
  return num !== 0 ? "是" : "否";
};
function success() {
  Message.success("成功删除");
  getList();
}
</script>

<style lang="scss" scoped></style>
