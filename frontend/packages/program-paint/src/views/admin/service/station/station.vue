<template>
  <div class="table-container">
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button type="primary" @click="openModal">
            {{ tc['新增'] }}
          </a-button>
          <a-button @click="getList">
            {{ tc['刷新'] }}
          </a-button>
          <div class="flex align-center">
            <a-select
              v-model="query.scope"
              placeholder="请选择"
              style="width: 120px"
              :options="scopeOptions"
              @change="getList"
            >
            </a-select>
          </div>
        </div>
        <div>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </div>
    </a-card>
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :loading="loading"
        page-position="bottom"
        :bordered="false"
        size="small"
        :columns="watchColumn"
        column-resizable
        :data="tableData"
        :row-selection="rowSelection"
        row-key="stationId"
        :scroll="{ x: '100%', y: '740px' }"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showTotal: true,
        }"
        @page-change="pageChange"
      >
        <template #status="{ record }">
          <a-tag :color="record.status === '0' ? 'green' : 'red'">
            {{ isOnline(record.status) }}
          </a-tag>
        </template>
        <template #optional="{ record }">
          <div class="flex justify-center gc-4">
            <a-link @click="editItem(record)">
              {{ tc['编辑'] }}
            </a-link>
            <InDelete @ok="delByIds(record.stationId)">
              {{ tc['删除'] }}
            </InDelete>
          </div>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:visible="showStation"
      :draggable="true"
      :title="t['操作']"
      :footer="false"
      :mask-closable="false"
      width="800px"
    >
      <a-row :gutter="24">
        <a-col :span="12">
          <a-card
            :title="t['基站列表']"
            :bordered="false"
            :body-style="{ padding: `10px 0` }"
          >
            <a-table
              v-bind="comTableConfig"
              :columns="newColumns"
              :data="newStationList"
            >
              <template #option="{ record }">
                <a-button @click="selectNewStation(record)">
                  <IconCheck />
                </a-button>
              </template>
            </a-table>
          </a-card>
        </a-col>
        <a-col :span="12">
          <a-form
            :model="form"
            layout="vertical"
            @submit-success="handleSubmit"
          >
            <a-form-item
              field="stationName"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['基站名称']"
              :message="tc['必填']"
            >
              <a-input v-model="form.stationName" />
            </a-form-item>
            <a-form-item
              field="stationNum"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['基站编码']"
            >
              <a-input v-model="form.stationNum" />
            </a-form-item>
            <a-form-item field="stationIp" :label="t['基站IP']">
              <a-auto-complete v-model="form.stationIp" :data="IPData" />
            </a-form-item>
            <a-form-item
              field="mac"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['MAC地址']"
            >
              <a-auto-complete v-model="form.mac" :data="MacData" />
            </a-form-item>
            <a-form-item>
              <div class="flex justify-between w-100">
                <a-button type="outline" html-type="submit">
                  {{ t['确定'] }}
                </a-button>
                <a-popover trigger="click" position="tr">
                  <template #content>
                    <div style="width: 300px">
                      <div class="flex flex-col gr-4">
                        <h3>{{ t['更新基站'] }}</h3>
                        <a-select
                          v-model="upgradeConfig.type"
                          :options="updateOptions"
                        ></a-select>
                        <a-button @click="upload">
                          {{ tc['上传文件'] }}
                          <IconUpload />
                        </a-button>
                        <div class="flex flex-nowrap">
                          <div class="text-nowrap">{{ t['文件'] }}</div>
                          <a-tag>
                            {{ upgradeConfig.uri || t['未上传'] }}
                          </a-tag>
                        </div>

                        <a-button type="primary" @click="upgrade">
                          {{ t['上传'] }}
                        </a-button>
                      </div>
                    </div>
                  </template>
                  <a-button v-if="form.stationId">
                    {{ tc['更新'] }}<IconCaretUp />
                  </a-button>
                </a-popover>
              </div>
            </a-form-item>
          </a-form>
        </a-col>
      </a-row>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import {
    listStation,
    delStation,
    addStation,
    updateStation,
    getStationNews,
    upgradeStation,
  } from '@/api/service/station/station';
  import useTableConfig from '@/hook/useTableConfig';
  import { onMounted, ref } from 'vue';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { getResult } from '@/utils/form';
  import { NewStation, Station } from '@/api/service/station/types';
  import { isOnline } from '@/data/system/status';
  import { useUploadFile } from '@/utils/file';
  import { updateFile } from '@/api/service/utils';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { scopeOptions } from '@/data/system/selection';
  import {
    columns,
    form,
    newStationColumns,
    showStation,
    resetForm,
  } from './form';
  import InDelete from '../../components/InDelete.vue';

  const watchColumn = useTranslateTable('基站管理', columns);
  const newColumns = useTranslateTable('基站管理', newStationColumns);
  const t = translate('基站管理');
  const tc = translate('公共模块');
  const IPData = ['192.168.0.164'];
  const MacData = ['46:90:52:5D:32:1E'];
  const newStationList = ref<Array<NewStation>>();
  const loading = ref(true);

  const queryObject = {
    pageNum: 1,
    total: 0,
    pageSize: 10,
    scope: '3',
  };
  const query = ref<IQueryParams>({
    ...queryObject,
  });
  const updateOptions = [
    {
      label: t.value['网关应用'],
      value: 0,
    },
    {
      label: t.value['基站射频'],
      value: 1,
    },
    {
      label: 'webSocket',
      value: 2,
    },
  ];
  const tableData = ref([] as Array<Station>);
  const upgradeConfig = ref({
    type: 0,
    uri: null,
    id: '',
  });
  const getList = async () => {
    loading.value = true;
    console.log('==');

    try {
      const { rows, total } = await listStation({
        pageNum: query.value.pageNum,
        pageSize: query.value.pageSize,
        orderByColumn: 'create_time',
        isAsc: 'desc',
        scope: query.value.scope,
      });
      tableData.value = rows;
      query.value.total = total;
      loading.value = false;
    } catch (error) {
      loading.value = false;
    }
  };
  /**
   * 注释:编辑模块
   *
   * */
  const editItem = (item: Station) => {
    form.value = {
      ...item,
    };
    showStation.value = true;
  };
  /**
   * 注释:提交校验
   *
   * */
  const handleSubmit = async (val: any) => {
    if (form.value.stationId) {
      const res = await updateStation(form.value);
      getResult(res, getList, form.value);
    } else {
      const res = await addStation(form.value);
      getResult(res, getList, form.value);
    }
    showStation.value = false;
  };

  const openModal = () => {
    resetForm();
    showStation.value = true;
  };
  const { rowSelection, selectedKeys, comTableConfig } =
    useTableConfig(columns);

  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  async function delByIds(id: string) {
    let ids = [];
    if (id) {
      ids = [id];
    } else {
      ids = selectedKeys.value;
    }
    const result = await delStation(ids);
    getResult(result, getList, form.value);
    selectedKeys.value = [];
  }
  getStationNews().then((res) => {
    newStationList.value = res.data;
  });
  onMounted(() => {
    getList();
  });

  const selectNewStation = (item: NewStation) => {
    form.value.stationIp = item.stationIp;
    form.value.stationNum = item.stationNum;
    form.value.mac = item.mac;
  };
  const upload = async () => {
    const file = await useUploadFile();
    const result = await updateFile(file);
    upgradeConfig.value.uri = result.data.data as any;
  };
  /**
   * 注释: 基站升级
   *
   * */
  const upgrade = async () => {
    upgradeConfig.value.id = form.value.stationId;
    const result = await upgradeStation(upgradeConfig.value);
    getResult(result, getList, form.value);
  };
</script>
