<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button size="mini" @click="edit">添加</a-button>
      </div>
      <div class="flex gc-4">
        <a-input-search
          search-button
          size="mini"
          v-model="query.tagCode"
          @click="search"
          @keydown.enter="search"
          :button-text="tc['搜索']"
        />
        <a-button size="mini" @click="resetQuery" status="danger">
          {{ tc["重置"] }}
        </a-button>
      </div>
      <div class="align-center flex">
        <a-popover trigger="click">
          <a-button size="mini"><IconSettings /></a-button>
          <template #content>
            <a-transfer
              :data="transferColumns"
              v-model:model-value="filter"
              :title="['已隐藏', '已显示']"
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
      v-bind="comTableConfig"
      :scroll="{ x: '100%', y: '740px' }"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="columnsData"
      @filter-change="filterChange"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="id"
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
    </a-table>

    <a-modal
      body-class="p-0 modal-class"
      :style="{
        width: '80%',
        height: '94%',
        left: '10%',
        top: '3%',
        'box-shadow': '0 0 125px #3a3a3a8e',
      }"
      v-model:visible="form.visible"
      @ok="submit"
      fullscreen
      title="操作"
    >
      <new-scheduled></new-scheduled>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { addJobs, jobsList } from "@/api/service/scheduled/scheduled";
import { QueueItem } from "@/api/service/sendqueue/types";
import useTableConfig from "@/hook/useTableConfig";
import { computed, onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns, transferColumns } from "./columns";
import translate from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";
import newScheduled from "./new-scheduled.vue";
import { form } from ".";
import { getColumns } from "../../utils/form";

const { rowSelection, comTableConfig } = useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
const t = translate("定时任务");
const tc = translate("公共模块");
const initFilter = ["name", "type", "start", "stop"];
const selectedKeys = ref([]);
const filter = ref<any[]>(initFilter);
const query = ref<{ [key: string]: any }>({
  tagCode: "",
  pageNum: 1,
  pageSize: 10,
  total: 10,
});
function getList() {
  jobsList(query.value).then((res) => {
    tableData.value = res.rows;
    query.value.total = res.total;
  });
}

onMounted(() => {
  getList();
});

function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

async function delByIds() {
  // const result = await delSendqueue(selectedKeys.value);
  // selectedKeys.value = [];
  // getResult(result, getList, tableData.value);
  // selectedKeys.value = [];
}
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
const columnsData = computed(() => {
  return getColumns(columns).filter((item) => {
    item.title = t.value[item.title as string];
    return (
      Object.values(filter.value).findIndex((e) => e === item.dataIndex) > -1
    );
  });
});
/**
 * todo:
 *
 * */
const edit = () => {
  form.value.visible = true;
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

const setColumns = () => {
  if (filter.value.length === 0) {
    filter.value = initFilter;
  }
};

/**
 * todo:
 *
 * */
const submit = () => {
  const fields = form.value.posts.map((item) => {
    return {
      [item.key]: item.value,
    };
  });
  let details = {
    goods: form.value.goods,
    fields,
    work: form.value.rangDate,
  };
  const post = {
    name: form.value.name,
    type: form.value.type,
    start: form.value.rangeTime[0],
    stop: form.value.rangeTime[1],
    details: JSON.stringify(details),
    status: "0",
    deptId: "1",
  };
  console.log(post);
  addJobs(post).then((res) => {
    console.log(res);
  });
};
</script>

<style lang="scss" scoped></style>
