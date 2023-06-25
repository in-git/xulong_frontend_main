<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div></div>
      <div class="flex gc-4">
        <a-input-search
          search-button
          size="mini"
          v-model="query.tagCode"
          @click="search"
          @keydown.enter="search"
          :button-text="tc['搜索']"
          :placeholder="t['价签编码']"
        />
        <a-button size="mini" @click="resetQuery" status="danger">
          {{ tc["重置"] }}
        </a-button>
      </div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      @page-size-change="pageSizeChange"
      v-bind="comTableConfig"
      :scroll="{ x: '100%', y: '720px' }"
      page-position="bottom"
      class="my-table"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      @filter-change="filterChange"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="queueId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #status="{ record }">
        <a-tag :color="getQueueStatus(record.status)?.color" size="small">
          {{ getQueueStatus(record.status)?.text }}
        </a-tag>
      </template>
      <template #actions="{ record }">
        <a-button
          size="mini"
          @click="retry(record)"
          :disabled="record.status !== '4'"
          >{{ t["重新下发"] }}</a-button
        >
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { delSendqueue, listSendqueue } from "@/api/service/sendqueue/sendqueue";
import { QueueItem } from "@/api/service/sendqueue/types";
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref, watch } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns } from "./columns";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";
import { getResult } from "@/utils/form";
import { reissue } from "@/api/service/sendqueue/sendqueue";

const { rowSelection, selectedKeys, comTableConfig } = useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
const t = translate("下发队列");
const tc = translate("公共模块");

/**
 * todo:
 *
 * */
const props = defineProps<{
  tagCode?: string;
}>();
/* 翻译后的表格列 */
const watchColumn = useTranslateTable("下发队列", columns);
const query = ref<{ [key: string]: any }>({
  tagCode: "",
  pageNum: 1,
  pageSize: 20,
  total: 0,
});

function getList() {
  listSendqueue(query.value).then((res) => {
    tableData.value = res.rows;
    query.value.total = res.total;
  });
}

onMounted(() => {
  getList();
});
watch(props, () => {
  if (!props.tagCode) {
    return;
  } else {
    query.value.tagCode = props.tagCode;
  }
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

async function delByIds() {
  const result = await delSendqueue(selectedKeys.value);
  selectedKeys.value = [];
  getResult(result, getList, tableData.value);
  selectedKeys.value = [];
}
/**
 * todo:
 *
 * */
const retry = async (item: QueueItem) => {
  const result = await reissue(item.queueId);
  getResult(result, getList, tableData.value);
};
/**
 * todo:
 *
 * */
const resetQuery = () => {
  query.value = {
    tagCode: "",
    pageNum: 1,
    pageSize: 10,
    total: 10,
  };
  getList();
};
const filterChange = (dataIndex: string, filteredValues: string[]) => {
  if (dataIndex === "resolutionDesc") {
    dataIndex = "resolutionId";
  }
  query.value[dataIndex] = filteredValues[0];
  getList();
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};

const search = () => {
  query.value.pageNum = 1;
  getList();
};
</script>

<style lang="scss" scoped></style>
