<template>
  <div>
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <a-button @click="add">{{ tc['新增'] }}</a-button>
        <div class="flex">
          <div class="flex gc-4">
            <a-button status="warning" @click="resetQuery">
              {{ tc['重置'] }}
            </a-button>
            <a-input-search
              v-model="query.name"
              search-button
              :button-text="tc['搜索']"
              @click="search"
              @keydown.enter="search"
            />
          </div>
          <a-divider direction="vertical" class="h-100"></a-divider>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="deleteItem" />
        </div>
      </div>
    </a-card>
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        size="medium"
        :bordered="false"
        :scroll="{ x: '100%', y: '740px' }"
        page-position="bottom"
        :columns="columnsData"
        :data="tableData"
        :row-selection="rowSelection"
        row-key="id"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true,
        }"
        @page-size-change="pageSizeChange"
        @filter-change="filterChange"
        @page-change="pageChange"
      >
        <template #type="{ record }">
          <a-tag>
            {{ getType(record.type)?.label }}
          </a-tag>
        </template>
        <template #status="{ record }">
          <a-switch
            :model-value="record.status === '0'"
            checked-color="#47976Caa"
            unchecked-color="#FF5400aa"
            disabled
          ></a-switch>
        </template>
        <template #actions="{ record }">
          <div class="flex gc-4 justify-center">
            <a-link @click="editItem(record)">
              {{ tc['编辑'] }}
            </a-link>
            <InDelete status="danger" @ok="deleteItem(record.id)">
              {{ tc['删除'] }}
            </InDelete>
          </div>
        </template>
      </a-table>
    </a-card>

    <CreateScheduled
      v-if="form.visible"
      @on-close="form.visible = false"
    ></CreateScheduled>
  </div>
</template>

<script setup lang="ts">
  import { delJobs, jobsList } from '@/api/service/scheduled/scheduled';
  import { QueueItem } from '@/api/service/sendqueue/types';
  import useTableConfig from '@/hook/useTableConfig';
  import { computed, onMounted, ref } from 'vue';
  import translate from '@/hook/useTranslate';
  import { getResult } from '@/utils/form';
  import { Scheduled, ScheduledDetails } from '@/api/service/scheduled/type';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { useEventBus } from '@vueuse/core';
  import InDelete from '../../components/InDelete.vue';
  import { columns } from './columns';
  import { form, getType, productKeys, resetForm } from '.';
  import { getColumns } from '../../utils/form';
  import CreateScheduled from './create-scheduled.vue';

  const bus = useEventBus('refresh');
  const { rowSelection, comTableConfig } = useTableConfig(columns);
  const tableData = ref([] as Array<QueueItem>);
  const t = translate('定时任务');
  const tc = translate('公共模块');
  const selectedKeys = ref<string[]>([]);
  const loading = ref(true);

  const query = ref<IQueryParams>({
    name: '',
    pageNum: 1,
    pageSize: 30,
    total: 10,
    orderByColumn: 'create_time',
    isAsc: 'desc',
  });

  const getList = async () => {
    loading.value = true;
    const { rows, total } = await jobsList(query.value);
    tableData.value = rows;
    query.value.total = total;
    loading.value = false;
  };
  bus.on(() => {
    getList();
  });
  onMounted(() => {
    getList();
  });

  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  const resetQuery = () => {
    query.value = {
      tagCode: '',
      pageNum: 1,
      pageSize: 10,
      total: 10,
    };
    getList();
  };
  const columnsData = computed(() => {
    return getColumns(columns).filter((item) => {
      item.align = 'center';
      item.slotName = item.dataIndex;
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
    form.value.template = details.template as any;
    productKeys.value = details.goods;
    form.value.fields = details.fields.map((e: any) => {
      if (e.type === 0) {
        e.value = Math.ceil(e.value * 100);
      }
      return e;
    });

    if (item.type === '0' || item.type === '2') {
      form.value.rangDate = [
        `${details.work[0]} ${item.start}`,
        `${details.work[1]} ${item.stop}`,
      ];
      // form.value.rangDate = [item.start, item.stop];
    } else if (item.type === '3') {
      form.value.work = details.work;
    }
  };

  const add = () => {
    resetForm();
    form.value.visible = true;
  };
  const filterChange = (dataIndex: string, filteredValues: string[]) => {
    if (dataIndex === 'resolutionDesc') {
      dataIndex = 'resolutionId';
    }
    // eslint-disable-next-line prefer-destructuring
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

  const deleteItem = async (id?: string) => {
    const ids = id ? [id] : selectedKeys.value;
    const result = await delJobs(ids);
    getResult(result, getList, null);
  };
</script>

<style lang="scss" scoped></style>
