<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div></div>
      <div class="flex">
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
        <a-input-search
          search-button
          v-model="query.tagCode"
          @click="getList"
          @keydown.enter="getList"
          :placeholder="t['价签编码']"
        />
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
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
const t = translate("下发队列");
/* 翻译后的表格列 */
const watchColumn = useTranslateTable("下发队列", columns);
const query = ref({
  tagCode: "",
  pageNum: 1,
  pageSize: 10,
});
function getList() {
  listSendqueue(query.value).then((res) => {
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
