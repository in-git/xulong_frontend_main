<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button shape="circle" @click="getList">
          <IconRefresh />
        </a-button>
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
      row-key="queueId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #status="{ record }">
        <a-tag :color="getQueueStatus(record.status)?.color" size="small">
          {{ getQueueStatus(record.status)?.text }}
        </a-tag>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { delSendqueue, listSendqueue } from "@/api/service/sendqueue/sendqueue";
import { QueueItem } from "@/api/service/sendqueue/types";
import useTableConfig from "@/hook/useTableConfig";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns } from "./columns";
import { useTranslateTable } from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
/* 翻译后的表格列 */
const watchColumn = useTranslateTable("下发队列", columns);

function getList() {
  listSendqueue({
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
  delSendqueue(selectedKeys.value).then((res) => {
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
