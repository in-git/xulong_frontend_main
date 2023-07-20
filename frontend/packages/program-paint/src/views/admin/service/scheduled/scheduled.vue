<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button size="mini" @click="edit">{{ tc['新增'] }}</a-button>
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
        <InDelete @ok="deleteItem" :disabled="selectedKeys.length <= 0" />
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

      <template #actions="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" type="outline" @click="editItem(record)">
            {{ tc["编辑"] }}
          </a-button>
          <InDelete @ok="deleteItem(record.id)" size="mini" status="danger">
            {{ tc["删除"] }}
          </InDelete>
        </div>
      </template>
    </a-table>

    <a-modal
      body-class="p-0 modal-class h-100"
      :style="{
        width: '80%',
        height: '94%',
        left: '10%',
        top: '3%',
        'box-shadow': '0 0 125px #3a3a3a8e',
      }"
      v-model:visible="form.visible"
      fullscreen
      :title="tc['操作']"
    >
      <new-scheduled class="h-100"></new-scheduled>
      <template #footer>
        <a-button @click="resetForm">{{ tc["取消"] }}</a-button>
        <a-button @click="submit" type="primary">{{ tc["确定"] }}</a-button>
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import {
  addJobs,
  delJobs,
  jobsList,
  updateJobs,
} from "@/api/service/scheduled/scheduled";
import { QueueItem } from "@/api/service/sendqueue/types";
import useTableConfig from "@/hook/useTableConfig";
import { computed, onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns, transferColumns } from "./columns";
import translate from "@/hook/useTranslate";
import { getQueueStatus } from "@/data/system/status";
import newScheduled from "./new-scheduled.vue";
import { form, resetForm } from ".";
import { getColumns } from "../../utils/form";
import { getResult } from "@/utils/form";
import { Scheduled, ScheduledDetails } from "@/api/service/scheduled/type";
import { getUserInfo } from "@/store/modules/user/utils";
import { delSendqueue } from "@/api/service/sendqueue/sendqueue";
import { IQueryParams } from "@/interface/http/IAxios";
import { Message } from "@arco-design/web-vue";

const { rowSelection, comTableConfig } = useTableConfig(columns);
const tableData = ref([] as Array<QueueItem>);
const t = translate("定时任务");
const tc = translate("公共模块");
const selectedKeys = ref([]);
const query = ref<IQueryParams>({
  tagCode: "",
  pageNum: 1,
  pageSize: 10,
  total: 10,
  orderByColumn: "create_time",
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
  const result = await delSendqueue(selectedKeys.value);
  selectedKeys.value = [];
  getResult(result, getList, tableData.value);
  selectedKeys.value = [];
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
    // item.title = t.value[item.title as string];
    item.align = "center";
    return item;
  });
});

const editItem = (item: Scheduled) => {
  resetForm();
  form.value.name = item.name;
  form.value.id = item.id;
  form.value.type = item.type;
  form.value.startTime = item.start;

  form.value.endTime = item.stop;
  form.value.rangeTime = [item.start, item.stop];

  form.value.visible = true;
  form.value.deptId = item.deptId;
  form.value.status = item.status;

  const details: ScheduledDetails = JSON.parse(item.details);
  form.value.goods = details.goods;
  form.value.fields = details.fields;
  if (item.type === "0" || item.type === "2") {
    form.value.rangDate = [
      details.work[0] + " " + item.start,
      details.work[1] + " " + item.stop,
    ];
    // form.value.rangDate = [item.start, item.stop];
  } else if (item.type === "3") {
    form.value.work = details.work;
  }
};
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

const submit = async () => {
  const userinfo = getUserInfo();
  if (form.value.name.length === 0) {
    Message.warning("任务名不能为空");
    return;
  }

  let details = {
    goods: form.value.goods,
    fields: form.value.fields,
    work: [] as string[],
  };
  let rangeTime: string[] = [];
  if (form.value.type === "0" || form.value.type === "2") {
    details.work = form.value.rangDate.map((item) => {
      return item.split(" ")[0];
    });
  } else if (form.value.type === "3") {
    details.work = form.value.work;
  }

  if (form.value.type === "1" || form.value.type === "3") {
    rangeTime = form.value.rangeTime;
  } else {
    rangeTime = form.value.rangDate.map((item) => {
      return item.split(" ")[1];
    });
  }
  if (!rangeTime[0] || !rangeTime[1]) {
    Message.warning("开始时间或者结束时间不能为空");
    return;
  }

  const post = {
    name: form.value.name,
    type: form.value.type,
    start: rangeTime[0],
    stop: rangeTime[1],
    details: JSON.stringify(details),
    status: form.value.status,
    deptId: userinfo.deptId,
    id: form.value.id,
  };

  let result = undefined;

  if (form.value.id.length > 0) {
    result = await updateJobs(post);
  } else {
    result = await addJobs(post);
  }
  getResult(result, getList, null);
  resetForm();
  form.value.visible = false;
};

/**
 * todo:
 *
 * */
const deleteItem = async (id?: string) => {
  const ids = id ? [id] : selectedKeys.value;
  const result = await delJobs(ids);
  getResult(result, getList, null);
};
</script>

<style lang="scss" scoped></style>
