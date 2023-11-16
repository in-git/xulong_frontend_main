<template>
  <div class="table-container">
    <div class="flex justify-between">
      <div></div>
      <div class="flex gc-4">
        <a-input-search
          v-model="query.keyword"
          search-button
          size="mini"
          :button-text="tc['搜索']"
          :placeholder="t['价签编码']"
          @click="search"
          @keydown.enter="search"
        />
        <a-button size="mini" status="danger" @click="resetQuery">
          {{ tc['重置'] }}
        </a-button>
      </div>
      <div class="flex align-center gc-4">
        <a-popover trigger="click">
          <a-button size="mini">{{ tc['列配置'] }}</a-button>
          <template #content>
            <a-transfer
              v-model:model-value="tableConfig.defaultField"
              :data="transferColumns()"
              :title="[tc['已隐藏'], tc['已显示']]"
              @change="setColumns"
            />
          </template>
        </a-popover>
        <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-model:selectedKeys="selectedKeys"
      :scroll="{ x: '100%', y: '740px' }"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="columnsData"
      :loading="loading"
      :data="tableData"
      :row-selection="rowSelection"
      row-key="queueId"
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
      <template #status="{ record }">
        <a-tag :color="getQueueStatus(record.status)?.color" size="small">
          {{ getQueueStatus(record.status)?.text }}
        </a-tag>
      </template>
      <template #optional="{ record }">
        <a-button
          size="mini"
          :disabled="record.status !== '4'"
          @click="retry(record)"
          >{{ t['重新下发'] }}
        </a-button>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
  import {
    delSendqueue,
    groupsList,
    listSendqueue,
    reissue,
  } from '@/api/service/sendqueue/sendqueue';
  import { QueueItem } from '@/api/service/sendqueue/types';
  import useTableConfig from '@/hook/useTableConfig';
  import { computed, onMounted, ref, watch } from 'vue';
  import { getColumns } from '@/views/admin/utils/form';
  import translate from '@/hook/useTranslate';
  import { getQueueStatus } from '@/data/system/status';
  import { getResult } from '@/utils/form';
  import { getQueueTableConfig } from '@/store/modules/form/form.utils';
  import InDelete from '@/views/admin/components/InDelete.vue';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { columns, transferColumns } from './columns';

  const { rowSelection, selectedKeys } = useTableConfig(columns);
  const tableData = ref([] as Array<QueueItem>);
  const t = translate('下发队列');
  const tc = translate('公共模块');
  const tableConfig = getQueueTableConfig();
  const loading = ref(true);

  const props = defineProps<{
    tagCode?: string;
    batchName?: string;
  }>();

  const query = ref<IQueryParams>({
    keyword: '',
    pageNum: 1,
    pageSize: 20,
    total: 0,
    batchName: undefined,
  });

  const getList = async () => {
    tableData.value = [];
    const { rows, total } = await listSendqueue(query.value);
    tableData.value = rows;
    query.value.total = total;
    loading.value = false;
  };
  const columnsData = computed(() => {
    return getColumns(columns).filter((item) => {
      item.title = t.value[item.title as string];
      item.align = 'center';
      if (!item.width) item.width = 120;
      item.slotName = item.dataIndex;
      return (
        Object.values(tableConfig.defaultField).findIndex(
          (e) => e === item.dataIndex
        ) > -1
      );
    });
  });
  watch(
    props,
    () => {
      loading.value = true;
      if (props.tagCode) {
        query.value.tagCode = props.tagCode;
        return;
      }

      if (props.batchName) {
        query.value.batchName = props.batchName;
      }
      getList();
    },
    { deep: true }
  );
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

  const retry = async (item: QueueItem) => {
    const result = await reissue(item.queueId);
    getResult(result, getList, null);
  };

  const setColumns = () => {
    if (tableConfig.defaultField.length === 0) {
      tableConfig.defaultField = [
        'tagCode',
        'goodsName',
        'status',
        'err',
        'sendTime',
        'index',
        'optional',
      ];
    }
  };

  const resetQuery = () => {
    query.value = {
      tagCode: '',
      pageNum: 1,
      pageSize: 10,
      total: 10,
    };
    getList();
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
</script>
