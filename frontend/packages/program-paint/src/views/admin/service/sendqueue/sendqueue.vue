<template>
  <div class="table-container">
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
      <div class="flex align-center gc-4">
        <a-popover trigger="click">
          <a-button size="mini">{{ tc['列配置'] }}</a-button>
          <template #content>
            <a-transfer
              :data="transferColumns()"
              v-model:model-value="tableConfig.defaultField"
              :title="[tc['已隐藏'], tc['已显示']]"
              @change="setColumns"
            />
          </template>
        </a-popover>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      @page-size-change="pageSizeChange"
      :scroll="{ x: '100%', y: '740px' }"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="columnsData"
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
import { computed, onMounted, ref, watch } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns, transferColumns } from "./columns";
import { getColumns } from "@/views/admin/utils/form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";
import { getResult } from "@/utils/form";
import { reissue } from "@/api/service/sendqueue/sendqueue";
import { getQueueTableConfig } from "@/store/modules/form/form.utils";
const { rowSelection, selectedKeys } = useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
const t = translate("下发队列");
const tc = translate("公共模块");
const tableConfig = getQueueTableConfig();
const props = defineProps<{
  tagCode?: string;
}>();
/* 翻译后的表格列 */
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

const columnsData = computed(() => {
  return getColumns(columns).filter((item) => {
    item.title = t.value[item.title as string];
    item.align = "center";
    if (!item.width) item.width = 120;
    item.slotName = item.dataIndex;
    return (
      Object.values(tableConfig.defaultField).findIndex(
        (e) => e === item.dataIndex
      ) > -1
    );
  });
});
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

const setColumns = () => {
  if (tableConfig.defaultField.length === 0) {
    tableConfig.defaultField = [
      "tagCode",
      "goodsName",
      "status",
      "err",
      "sendTime",
      "index",
      "optional",
    ];
  }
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
