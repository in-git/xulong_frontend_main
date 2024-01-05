<template>
  <div v-if="mode" class="table-container">
    <a-card :bordered="false">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button v-auth="userInfo" type="primary" @click="openModal">
            {{ t['新增'] }}
          </a-button>
          <Upgrade :selected-keys="selectedKeys" :ratio-list="ratioList" />

          <a-popover trigger="click" position="bl" :title="t['导出']">
            <a-button> {{ tc['导出'] }}<IconDown /> </a-button>
            <template #content>
              <div class="flex flex-col gr-4" style="width: 140px">
                <a-button @click="exportFile"> {{ t['标签信息'] }} </a-button>
                <a-button @click="exportManifestFile">
                  {{ t['设备清单'] }}
                </a-button>
                <a-button @click="exportRelationsFile">
                  {{ t['绑定关系'] }}
                </a-button>
              </div>
            </template>
          </a-popover>

          <a-popover
            trigger="click"
            position="bottom"
            :arrow-style="{ display: 'none' }"
            content-class="p-8"
          >
            <a-button>{{ t['表配置'] }}</a-button>
            <template #content>
              <GlobleTableConfig
                :table-config="getTagTableConfig().tableConfig"
              ></GlobleTableConfig>
            </template>
          </a-popover>

          <a-popover trigger="click">
            <a-button>{{ t['列配置'] }}</a-button>
            <template #content>
              <a-transfer
                v-model:model-value="tagTableConfig.defaultField"
                :data="transferColumns"
                :title="[tc['已隐藏'], tc['已显示']]"
                @change="setColumns"
              />
            </template>
          </a-popover>
        </div>

        <div>
          <a-link @click="showAssignment = true">{{ t['分配'] }}</a-link>
        </div>
      </div>
    </a-card>
    <div class="flex flex-s my-24">
      <div class="relative">
        <GlobalSearch
          v-model:keyword="query.keyword"
          :placeholder="t['请输入价签编码']"
          @search="search"
          @reset="resetQuery"
          @on-focus="condition.show = true"
        />
        <div v-show="condition.show" class="condition absolute">
          <div class="flex justify-between">
            <div>{{ t['区域'] }}</div>
            <div class="cursor-pointer" @click="condition.show = false">
              <IconClose :size="16" />
            </div>
          </div>
          <a-divider margin="8px" />
          <div class="flex flex-col gr-12">
            <div class="flex align-center justify-between">
              <div class="text-nowrap">{{ t['范围'] }}</div>
              <select
                v-model="query.scope"
                style="width: 120px"
                @change="getList"
              >
                <option
                  v-for="(item, key) in scopeOptions"
                  :key="key"
                  :value="item.value"
                  >{{ item.label }}</option
                >
              </select>
            </div>
            <div>
              <a-checkbox-group
                v-model="query.mType"
                :default-value="[]"
                :options="conditionOptions"
              >
              </a-checkbox-group>
            </div>

            <div class="mt-12">
              {{ t['耗时'] }}:
              <a-tag :color="condition.endTime / 1000 > 1 ? 'orange' : 'green'">
                {{ condition.endTime / 1000 }}s
              </a-tag>
            </div>
          </div>
        </div>
      </div>
    </div>
    <a-card>
      <a-table
        v-bind="tagTableConfig.tableConfig"
        v-model:selectedKeys="selectedKeys"
        :loading="loading"
        :size="tagTableConfig.tableConfig.size"
        :scroll="{ x: '100%', y: `${tagTableConfig.tableConfig.height}px` }"
        :columns="columnsData"
        :page-position="tagTableConfig.tableConfig.pagePosition"
        :bordered="{
          bodyCell: tagTableConfig.tableConfig.bordered.bodyCell,
          wrapper: tagTableConfig.tableConfig.bordered.wrapper,
          headerCell: tagTableConfig.tableConfig.bordered.headerCell,
          cell: tagTableConfig.tableConfig.bordered.cell,
        }"
        :data="tableData"
        :row-selection="{
          showCheckedAll: true,
          type: 'checkbox',
          onlyCurrent: false,
        }"
        row-key="tagId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: tagTableConfig.tableConfig.pagination.showJumper,
          showPageSize: tagTableConfig.tableConfig.pagination.showPageSize,
          showTotal: tagTableConfig.tableConfig.pagination.showTotal,
          simple: tagTableConfig.tableConfig.pagination.simple,
          showMore: tagTableConfig.tableConfig.pagination.showMore,
        }"
        @filter-change="filterChange"
        @sorter-change="sorterChange"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
      >
        <template #index="{ rowIndex }">
          <span>{{ rowIndex + 1 }}</span>
        </template>
        <template #imgSrc="{ record }">
          <div style="height: 60px" class="flex flex-s">
            <img
              v-if="record.imgSrc"
              :src="record.imgSrc"
              :preview="false"
              class="image"
              height="60"
              width="100"
              @error="onError(record)"
            />
          </div>
        </template>
        <template #rssi="{ record }">
          <a-progress :percent="record.rssi / 100"></a-progress>
        </template>
        <template #soc="{ record }">
          <a-progress :percent="record.soc / 100"></a-progress>
        </template>

        <template #tagCode="{ record }">
          <div
            class="cursor-pointer text-nowrap"
            @click.stop="copy(record.tagCode)"
          >
            <span v-html="highLight(record.tagCode)"></span>
            <IconCopy />
          </div>
        </template>
        <template #bindMode="{ record }">
          <a-tag>{{ getBindMode(record.bindMode) }}</a-tag>
        </template>
        <template #goodsName="{ record }">
          <div class="flex gc-4 justify-center">
            <template
              v-for="(item, key) in getTags(record.goodsName)"
              :key="key"
            >
              <a-tooltip :content="item">
                <a-tag>
                  {{ item.slice(0, 6) }}
                </a-tag>
              </a-tooltip>
            </template>
          </div>
        </template>
        <template #barcode="{ record }">
          <div class="flex gc-4 justify-center">
            <template v-for="(item, key) in getTags(record.barcode)" :key="key">
              <a-tooltip :content="item">
                <a-tag>
                  {{ item.slice(0, 6) }}
                </a-tag>
              </a-tooltip>
            </template>
          </div>
        </template>
        <!-- 状态 -->
        <template #status="{ record }">
          <a-tag :color="record.status === '1' ? 'red' : 'green'">
            {{ isOnline(record.status) }}
          </a-tag>
        </template>
        <template #optional="{ record }">
          <div class="flex gc-4 justify-center">
            <a-link @click="send(record)">
              {{ t['下发'] }}
            </a-link>
            <a-link @click="getHistory(record)"> {{ t['记录'] }} </a-link>
            <a-link @click="editTag(record)">
              <IconEdit /> {{ t['编辑'] }}
            </a-link>
            <!-- <InDelete status="danger" @ok="delByIds(record.tagId)">
              <IconDelete />
            </InDelete> -->
          </div>
        </template>
        <template #tagColor="{ record }">
          {{ tc[record.tagColor] }}
        </template>
      </a-table>
    </a-card>

    <!-- 模态框 -->
    <a-modal
      v-model:visible="showForm"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
      width="500px"
    >
      <a-card :bordered="false">
        <a-form
          :model="form"
          @submit="updateTag"
          :wrapper-col-props="{ span: 16 }"
        >
          <a-form-item
            field="tagCode"
            :rules="{
              required: true,
              maxLength: 18,
              minLength: 16,
              message: tc['校验失败'],
            }"
            :label="t['价签编码']"
          >
            <a-input
              v-model="form.tagCode"
              :min-length="16"
              :max-length="18"
              allow-clear
              show-word-limit
            />
          </a-form-item>

          <a-form-item
            field="location"
            :rules="{
              message: tc['校验失败'],
            }"
            :label="t['区域']"
          >
            <a-input v-model="form.location" allow-clear show-word-limit />
          </a-form-item>

          <!--  -->
          <a-form-item
            field="resolutionId"
            :rules="{ required: true, message: tc['校验失败'] }"
            :label="t['价签尺寸']"
          >
            <a-select
              v-model="form.resolutionId"
              :options="ratioList"
            ></a-select>
          </a-form-item>
          <!--  -->
          <a-form-item
            field="tagColor"
            :rules="{ required: true, message: tc['校验失败'] }"
            :label="t['价签颜色']"
          >
            <a-select
              v-model="form.tagColor"
              :options="deviceColorList"
            ></a-select>
          </a-form-item>

          <a-form-item
            field="stationId"
            :rules="{ message: tc['校验失败'] }"
            :label="t['选取基站']"
          >
            <a-select
              v-model="form.stationId"
              :options="stationList"
            ></a-select>
          </a-form-item>

          <!-- <a-form-item field="mac" :label="t['mac']">
          <a-auto-complete v-model="form.mac" :data="macData" />
        </a-form-item> -->
          <a-form-item field="bindMode" :label="t['绑定模式']">
            <a-radio-group v-model="form.bindMode">
              <a-radio value="1">{{ t['手动'] }}</a-radio>
              <a-radio value="0">{{ t['自动'] }}</a-radio>
            </a-radio-group>
          </a-form-item>
          <a-form-item>
            <div class="w-100 text-right">
              <a-button class="mr-4" @click="showForm = false">取消 </a-button>
              <a-button html-type="submit" type="primary">
                {{ t['保存'] }}
              </a-button>
            </div>
          </a-form-item>
        </a-form></a-card
      >
    </a-modal>
    <a-modal
      v-model:visible="showDispatch"
      :title="t['操作']"
      fullscreen
      :footer="false"
      body-class="p-0 modal-class"
      :style="{
        width: '94%',
        height: '94%',
        left: '3%',
        top: '3%',
      }"
    >
      <Dispatch />
    </a-modal>
  </div>
  <div v-else>
    <Device v-model:mode="mode" />
  </div>

  <a-modal
    v-model:visible="historyModal.show"
    fullscreen
    body-class="p-16 modal-class"
    :style="{
      width: '94%',
      height: '94%',
      left: '3%',
      top: '3%',
    }"
    :title="t['下发队列']"
  >
    <HistoryVue :tag-code="historyModal.tagCode" />
  </a-modal>
  <AssignmentVue></AssignmentVue>
</template>

<script setup lang="ts">
  import { queryResolution } from '@/api/service/device/device';
  import {
    addPriceTag,
    downloadFile,
    listPriceTag,
    manifestFile,
    relations,
    updatePriceTag,
  } from '@/api/service/priceTag/priceTag';
  import { Tag } from '@/api/service/priceTag/types';
  import { queryStation } from '@/api/service/station/station';
  import { deviceColorList, scopeOptions } from '@/data/system/selection';
  import { getBindMode, isOnline } from '@/data/system/status';
  import translate from '@/hook/useTranslate';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { getTagTableConfig } from '@/store/modules/form/form.utils';
  import { getUserInfo } from '@/store/modules/user/utils';
  import { getResult } from '@/utils/form';
  import { camelToUnderline } from '@/utils/reg';
  import { copyText, importAssets } from '@/utils/utils';
  import { SelectOption, TableColumnData } from '@arco-design/web-vue';
  import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
  import GlobalSearch from '../../components/GlobalSearch.vue';
  import GlobleTableConfig from '../../components/GlobleTableConfig.vue';
  import { getColumns } from '../../utils/form';
  import Device from '../device/device.vue';
  import Dispatch from '../device/dispatch.vue';
  import { goodsList, showDispatch } from '../device/form';
  import HistoryVue from '../sendqueue/details/details.vue';
  import AssignmentVue from './assignment/Assignment.vue';
  import { columns } from './columns';
  import {
    form,
    resetForm,
    selectedKeys,
    showAssignment,
    showForm,
    stationList,
    tableData,
    transferColumns,
  } from './form';
  import { conditionOptions } from './options';
  import Upgrade from './upgrade.vue';

  const queryObject = {
    pageNum: 1,
    pageSize: 20,
    total: 0,
    isAsc: 'asc',
    // 4 represents location.
    mType: [0, 1, 2, 3, 4, 5],
    orderByColumn: 'tag_code',
    keyword: '',
    scope: 3,
  };
  const userInfo = getUserInfo();
  const t = translate('价签管理');
  const tc = translate('公共模块');
  const columnsData = ref<TableColumnData[]>([]);

  const tagTableConfig = computed(() => {
    return getTagTableConfig();
  });

  const condition = ref({
    show: false,
    startTime: 0,
    endTime: 0,
  });
  // const filter = ref<any[]>(initFilter.value);
  const keyword = ref('');
  const historyModal = ref({
    show: false,
    tagCode: '',
    id: '',
  });

  const getHistory = (record: { tagCode: string }) => {
    copyText(record.tagCode);
    historyModal.value.show = true;
    historyModal.value.tagCode = record.tagCode;
  };

  const onError = (item: Tag) => {
    item.imgSrc = importAssets('image/error.png');
  };
  const loading = ref(false);

  const mode = ref(true);

  const ratioList = ref<Array<SelectOption>>([]);

  const query = ref<IQueryParams>({
    ...queryObject,
  });
  const exportFile = async () => {
    await downloadFile();
  };
  const exportManifestFile = async () => {
    await manifestFile();
  };

  const exportRelationsFile = async () => {
    await relations();
  };
  /**
   * 注释:价签尺寸列表
   *
   * */
  const getResolutions = async () => {
    const result = await queryResolution();
    ratioList.value = result.data.map((item: any) => {
      return {
        label: item.description,
        value: item.resolutionId,
      };
    });
  };

  function highLight(text: string) {
    // 创建匹配关键字的正则表达式，忽略大小写
    const regex = new RegExp(keyword.value, 'gi');
    // 用 <span> 标签包裹匹配到的关键字
    const highlightedText = text?.replace(
      regex,
      (match) => `<span style='color:red'>${match}</span>`
    );
    return highlightedText;
  }
  /* 获取价签列表 */
  async function getList() {
    loading.value = true;
    /* calculate time */
    condition.value.startTime = new Date().getTime();
    let flag: any = 0;
    flag = setInterval(() => {
      condition.value.endTime =
        new Date().getTime() - condition.value.startTime;
    });
    const result = await listPriceTag(query.value);
    clearInterval(flag);
    /* calculate time */

    tableData.value = result.rows.map((e) => {
      if (e.imgSrc) {
        e.imgSrc += `?cache=${Math.random()}`;
      }
      return e;
    });

    query.value.total = result.total;
    loading.value = false;

    columns.forEach((item) => {
      if (item.dataIndex === 'resolutionDesc' && item.filterable) {
        item.filterable.filter = null as any;
        item.filterable.filters = ratioList.value.map((m: any) => {
          return {
            text: m.label,
            value: m.value,
          };
        });
      }
    });
  }
  const search = () => {
    query.value.pageNum = 1;
    keyword.value = query.value.keyword;

    getList();
    condition.value.show = true;
  };
  const closeCondition = () => {
    condition.value.show = false;
  };
  document.onmousedown = (e) => {
    const target = e.target as HTMLElement;
    if (!(target.closest('.global-search') || target.closest('.condition'))) {
      closeCondition();
    }
  };

  onUnmounted(() => {
    document.onmousedown = null;
    selectedKeys.value = [];
  });

  const setColumnsData = () => {
    columnsData.value = getColumns(columns).filter((item) => {
      item.title = t.value[item.title as string];
      item.align = 'center';
      if (!item.width) item.width = 120;
      item.slotName = item.dataIndex;
      return (
        Object.values(tagTableConfig.value.defaultField).findIndex(
          (e) => e === item.dataIndex
        ) > -1
      );
    });
  };

  watch(
    tagTableConfig,
    () => {
      setColumnsData();
    },
    { deep: true }
  );

  const getStations = () => {
    queryStation().then((res) => {
      stationList.value = res.data.map((item: any) => {
        return {
          label: item.stationNum,
          value: item.stationId,
        };
      });
    });
  };
  onMounted(async () => {
    await getStations();
    await getResolutions();
    await getList();
    setColumnsData();
  });

  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  async function editTag(tag: Tag) {
    form.value = tag;
    showForm.value = true;
  }
  const getTags = (tagName: string): string[] => {
    if (!tagName) {
      return [];
    }
    if (tagName.includes(',')) {
      return tagName.split(',');
    }
    return [tagName];
  };
  const setColumns = () => {
    if (tagTableConfig.value.defaultField.length === 0) {
      tagTableConfig.value.defaultField = [
        'index',
        'tagCode',
        'storeName',
        'refreshTimes',
        'resolutionDesc',
        'centigrade',
        'soc',
        'optional',
      ];
    }
  };

  const updateTag = async (val: any) => {
    if (val.errors) return;
    if (form.value.tagId) {
      const res = await updatePriceTag(form.value);
      getResult(res, getList, form.value);
    } else {
      const res = await addPriceTag(form.value);
      getResult(res, getList, form.value);
    }
    showForm.value = false;
  };
  /**
   * 注释: 重置搜索
   *
   * */
  const resetQuery = () => {
    selectedKeys.value = [];
    query.value = {
      ...queryObject,
    };
    keyword.value = '';
    getList();
  };
  const sorterChange = (columnName: string, asc: string) => {
    query.value.isAsc = asc.replace('end', '');
    query.value.orderByColumn = camelToUnderline(columnName);
    getList();
  };

  const pageSizeChange = (size: number) => {
    query.value.pageSize = size;
    getList();
  };

  /* 打开模态框 */
  const openModal = () => {
    resetForm();
    showForm.value = true;
  };

  const filterChange = (dataIndex: string, filteredValues: string[]) => {
    if (dataIndex === 'resolutionDesc') {
      dataIndex = 'resolutionId';
    }
    query.value.pageNum = 1;
    // eslint-disable-next-line prefer-destructuring
    query.value[dataIndex] = filteredValues[0];
    getList();
  };

  /**
   * 注释: 下发
   *
   * */
  const send = (item: Tag) => {
    form.value = item;
    goodsList.value = item.goodsList;
    showDispatch.value = true;
  };

  const copy = (text: string) => {
    copyText(text);
  };
</script>

<style scope lang="scss">
  @import './priceTag';
</style>
