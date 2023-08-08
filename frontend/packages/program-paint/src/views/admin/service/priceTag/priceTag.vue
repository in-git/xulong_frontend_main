<template>
  <div v-if="mode" class="table-container">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button size="mini" type="primary" @click="openModal">
          {{ t["新增"] }}
        </a-button>
        <Upgrade :selected-keys="selectedKeys" :ratio-list="ratioList" />

        <!-- <a-button @click="mode = !mode" size="mini">
          {{ t["卡片"] }}
        </a-button> -->

        <a-popover
          trigger="click"
          position="bottom"
          :arrow-style="{ display: 'none' }"
          content-class="p-8"
        >
          <a-button size="mini">{{ t["表配置"] }}</a-button>
          <template #content>
            <GlobleTableConfig
              :table-config="getTagTableConfig().tableConfig"
            ></GlobleTableConfig>
          </template>
        </a-popover>

        <a-popover trigger="click">
          <a-button size="mini">{{ t["列配置"] }}</a-button>
          <template #content>
            <a-transfer
              @change="setColumns"
              :data="transferColumns"
              v-model:model-value="tagTableConfig.defaultField"
              :title="[tc['已隐藏'], tc['已显示']]"
            />
          </template>
        </a-popover>

        <a-input-search
          size="mini"
          @search="getList"
          v-model="query.location"
          placeholder="search location"
        ></a-input-search>
      </div>

      <div class="flex gc-4 align-center">
        <GlobalUpload
          url="/priceTag/priceTag/xlsx"
          :download-array="downloadArray"
          :upload-array="uploadArray"
        />

        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <div class="flex flex-s my-24">
      <div class="relative">
        <GlobalSearch
          v-model:keyword="query.tagCode"
          @search="search"
          :placeholder="t['请输入价签编码']"
          @reset="resetQuery"
          @on-focus="condition.show = true"
        />
        <div class="condition absolute" v-show="condition.show">
          <div class="flex justify-between">
            <div>{{ t["区域"] }}</div>
            <div class="cursor-pointer" @click="condition.show = false">
              <IconClose :size="16" />
            </div>
          </div>
          <a-divider margin="8px" />
          <div>
            <a-checkbox-group
              :default-value="[]"
              :options="condition.options"
              v-model="query.mType"
            >
            </a-checkbox-group>
          </div>
          <div class="mt-12">
            {{ t["耗时"] }}:
            <a-tag :color="condition.endTime / 1000 > 1 ? 'orange' : 'green'">
              {{ condition.endTime / 1000 }}s
            </a-tag>
          </div>
        </div>
      </div>
    </div>
    <a-table
      @filter-change="filterChange"
      @sorter-change="sorterChange"
      :scroll="{ x: '100%', y: `${comTableConfig.height}px` }"
      :columns="columnsData"
      v-bind="comTableConfig"
      :page-position="comTableConfig.pagePosition"
      :bordered="{
        bodyCell: comTableConfig.bordered.bodyCell,
        wrapper: comTableConfig.bordered.wrapper,
        headerCell: comTableConfig.bordered.headerCell,
        cell: comTableConfig.bordered.cell,
      }"
      :data="tableData"
      :row-selection="{
        showCheckedAll: true,
        type: 'checkbox',
        onlyCurrent: false,
      }"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
      row-key="tagId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: comTableConfig.pagination.showJumper,
        showPageSize: comTableConfig.pagination.showPageSize,
        showTotal: comTableConfig.pagination.showTotal,
        simple: comTableConfig.pagination.simple,
        showMore: comTableConfig.pagination.showMore,
      }"
    >
      <template #index="{ rowIndex }">
        <span>{{ rowIndex + 1 }}</span>
      </template>
      <template #imgSrc="{ record }">
        <div style="height: 60px" class="flex flex-s">
          <a-image
            v-if="record.imgSrc"
            :src="record.imgSrc"
            :preview="false"
            :fit="'contain'"
            width="100"
            @error="onError(record)"
          >
          </a-image>
        </div>
      </template>
      <template #rssi="{ record }">
        <a-progress :percent="record.rssi / 100" size="small"></a-progress>
      </template>
      <template #soc="{ record }">
        <a-progress :percent="record.soc / 100" size="small"></a-progress>
      </template>

      <template #tagCode="{ record }">
        <div class="cursor-pointer text-nowrap" @click="getHistory(record)">
          <span v-html="highLight(record.tagCode)"></span>
          <IconHistory class="mx-8" />
          <IconCopy @click.stop="copy(record.tagCode)" />
        </div>
      </template>
      <template #bindMode="{ record }">
        <a-tag>{{ getBindMode(record.bindMode) }}</a-tag>
      </template>
      <!-- 状态 -->
      <template #status="{ record }">
        <a-tag :color="record.status === '1' ? 'red' : 'green'">
          {{ isOnline(record.status) }}
        </a-tag>
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" @click="send(record)">
            {{ t["下发"] }}
          </a-button>
          <a-button size="mini" @click="editTag(record)">
            {{ t["编辑"] }}
          </a-button>
          <InDelete status="danger" size="mini" @ok="delByIds(record.tagId)">
            <IconDelete />
          </InDelete>
        </div>
      </template>
      <template #tagColor="{ record }">
        {{ tc[record.tagColor] }}
      </template>
    </a-table>

    <!-- 模态框 -->
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form :model="form" layout="vertical" @submit="updateTag">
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
            :minLength="16"
            :max-length="18"
            allow-clear
            show-word-limit
            v-model="form.tagCode"
          />
        </a-form-item>

        <a-form-item
          field="location"
          :rules="{
            message: tc['校验失败'],
          }"
          :label="t['区域']"
        >
          <a-input allow-clear show-word-limit v-model="form.location" />
        </a-form-item>

        <!--  -->
        <a-form-item
          field="resolutionId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['价签尺寸']"
        >
          <a-select :options="ratioList" v-model="form.resolutionId"></a-select>
        </a-form-item>
        <!--  -->
        <a-form-item
          field="tagColor"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['价签颜色']"
        >
          <a-select
            :options="deviceColorList"
            v-model="form.tagColor"
            :field-names="{ label: 'title' }"
          ></a-select>
        </a-form-item>

        <a-form-item
          field="stationId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['选取基站']"
        >
          <a-select :options="stationList" v-model="form.stationId"></a-select>
        </a-form-item>

        <!-- <a-form-item field="mac" :label="t['mac']">
          <a-auto-complete v-model="form.mac" :data="macData" />
        </a-form-item> -->
        <a-form-item field="bindMode" :label="t['绑定模式']">
          <a-radio-group v-model="form.bindMode">
            <a-radio value="1">{{ t["手动"] }}</a-radio>
            <a-radio value="0">{{ t["自动"] }}</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit" size="mini" type="primary">
            {{ t["保存"] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
    <a-modal
      :title="t['操作']"
      v-model:visible="showDispatch"
      fullscreen
      :footer="false"
      body-class="p-0 modal-class"
      :style="{
        width: '94%',
        height: '94%',
        left: '3%',
        top: '3%',
        'box-shadow': '0 0 125px #3a3a3a8e',
      }"
    >
      <Dispatch />
    </a-modal>
  </div>
  <div v-else>
    <Device v-model:mode="mode" />
  </div>

  <a-modal
    fullscreen
    body-class="p-16 modal-class"
    :style="{
      width: '94%',
      height: '94%',
      left: '3%',
      top: '3%',
      'box-shadow': '0 0 125px #3a3a3a8e',
    }"
    :title="t['下发队列']"
    v-model:visible="historyModal.show"
  >
    <HistoryVue :tagCode="historyModal.tagCode" />
  </a-modal>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { computed, onMounted, ref, onUnmounted, watch } from "vue";
import InDelete from "../../components/InDelete.vue";
import {
  form,
  resetForm,
  uploadArray,
  downloadArray,
  transferColumns,
} from "./form";
import { Tag } from "@/api/service/priceTag/types";
import HistoryVue from "../sendqueue/sendqueue.vue";
import {
  listPriceTag,
  delPriceTag,
  updatePriceTag,
  addPriceTag,
} from "@/api/service/priceTag/priceTag";
import { Message, SelectOption, TableColumnData } from "@arco-design/web-vue";
import translate from "@/hook/useTranslate";
import { listResolution } from "@/api/service/device/device";
import { listStation } from "@/api/service/station/station";
import { getResult } from "@/utils/form";
import { deviceColorList } from "@/data/system/selection";
import { getBindMode, isOnline } from "@/data/system/status";
import Upgrade from "./upgrade.vue";
import { IQueryParams } from "@/interface/http/IAxios";
import { camelToUnderline } from "@/utils/reg";
import { copyText, importAssets } from "@/utils/utils";
import Dispatch from "../device/dispatch.vue";
import { form as deviceForm } from "../device/form";
import Device from "../device/device.vue";
import GlobalUpload from "../../components/GlobalUpload.vue";
import { getTagTableConfig } from "@/store/modules/form/form.utils";
import { getColumns } from "../../utils/form";
import GlobleTableConfig from "../../components/GlobleTableConfig.vue";
import GlobalSearch from "../../components/GlobalSearch.vue";
import { columns } from "./columns";
const t = translate("价签管理");
const tc = translate("公共模块");

const columnsData = ref<TableColumnData[]>([]);

const tagTableConfig = computed(() => {
  return getTagTableConfig();
});

const selectedKeys = ref([]);

const condition = ref({
  show: false,
  options: [
    {
      label: t.value["商品名称"],
      value: 0,
    },
    {
      label: t.value["模板名称"],
      value: 1,
    },
    {
      label: t.value["基站名称"],
      value: 2,
    },
    {
      label: t.value["价签编码"],
      value: 3,
    },
  ],
  startTime: 0,
  endTime: 0,
});
// const filter = ref<any[]>(initFilter.value);
const keyword = ref("");
const historyModal = ref({
  show: false,
  tagCode: "",
  id: "",
});
const showDispatch = ref(false);

const comTableConfig = computed(() => {
  return getTagTableConfig().tableConfig;
});
/**
 * 注释: 解绑商品
 *
 * */
const unbindGoods = async (item: Tag) => {
  item.goodsId = "";
  const result = await updatePriceTag(item);
  getResult(result, getList, null);
};
/**
 * 注释: 解绑模板
 *
 * */
const unbindTemplate = async (item: Tag) => {
  item.templateId = "";
  const result = await updatePriceTag(item);
  getResult(result, getList, null);
};

const getHistory = (record: { tagCode: string }) => {
  copyText(record.tagCode);
  historyModal.value.show = true;
  historyModal.value.tagCode = record.tagCode;
};

const onError = (item: Tag) => {
  item.imgSrc = importAssets("image/error.png");
};
const { loading } = useTableConfig(columns);
const tableData = ref([] as Array<Tag>);

const mode = ref(true);

const ratioList = ref<Array<SelectOption>>([]);

const stationList = ref<Array<SelectOption>>([]);

const query = ref<IQueryParams>({
  tagCode: "",
  pageNum: 1,
  pageSize: 20,
  total: 0,
  isAsc: "asc",
  mType: [0, 1, 2, 3],
  orderByColumn: "tag_code",
  /* If you want to query a location. */
  location: "",
});

/**
 * 注释:价签尺寸列表
 *
 * */
const getResolutions = async () => {
  const result = await listResolution();
  ratioList.value = result.rows.map((item) => {
    return {
      label: item.description,
      value: item.resolutionId,
    };
  });
};

listStation().then((res) => {
  stationList.value = res.rows.map((item) => {
    return {
      label: item.stationNum,
      value: item.stationId,
    };
  });
});
function highLight(text: string) {
  // 创建匹配关键字的正则表达式，忽略大小写
  const regex = new RegExp(keyword.value, "gi");
  // 用 <span> 标签包裹匹配到的关键字
  const highlightedText = text.replace(
    regex,
    (match) => `<span style='color:red'>${match}</span>`
  );
  return highlightedText;
}

const search = () => {
  query.value.pageNum = 1;
  keyword.value = query.value.tagCode;

  getList();
  condition.value.show = true;
};
const closeCondition = () => {
  condition.value.show = false;
};
document.onmousedown = (e) => {
  const target = e.target as HTMLElement;
  if (!(target.closest(".global-search") || target.closest(".condition"))) {
    closeCondition();
  }
};

onUnmounted(() => {
  document.onmousedown = null;
});
/* 获取价签列表 */
async function getList() {
  loading.value = true;
  /* calculate time */
  condition.value.startTime = new Date().getTime();
  let flag: any = 0;
  flag = setInterval(() => {
    condition.value.endTime = new Date().getTime() - condition.value.startTime;
  });
  const result = await listPriceTag(query.value);
  clearInterval(flag);
  /* calculate time */

  tableData.value = result.rows;
  query.value.total = result.total;
  loading.value = false;

  console.log(result);

  columns.map((item) => {
    if (item.dataIndex === "resolutionDesc" && item.filterable) {
      item.filterable.filter = null as any;
      item.filterable.filters = ratioList.value.map((item: any) => {
        return {
          text: item.label,
          value: item.value,
        };
      });
    }
  });
}

const setColumnsData = () => {
  columnsData.value = getColumns(columns).filter((item) => {
    item.title = t.value[item.title as string];
    item.align = "center";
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
onMounted(async () => {
  await getResolutions();
  await getList();
  setColumnsData();
});

function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

function editTag(tag: Tag) {
  form.value = { ...tag, modal: true };
}

const setColumns = () => {
  if (tagTableConfig.value.defaultField.length === 0) {
    tagTableConfig.value.defaultField = [
      "index",
      "tagCode",
      "storeName",
      "refreshTimes",
      "resolutionDesc",
      "centigrade",
      "soc",
      "optional",
    ];
  }
};

async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delPriceTag(ids);
  if (result.code === 200) {
    Message.success(result.msg);
    getList();
  }
  selectedKeys.value = [];
}

const updateTag = async (val: any) => {
  if (!!val.errors) return;
  if (form.value.tagId) {
    const res = await updatePriceTag(form.value);
    getResult(res, getList, form.value);
  } else {
    const res = await addPriceTag(form.value);
    getResult(res, getList, form.value);
  }
};
/**
 * 注释: 重置搜索
 *
 * */
const resetQuery = () => {
  selectedKeys.value = [];
  query.value = {
    tagCode: "",
    pageNum: 1,
    pageSize: 20,
    total: 0,
    isAsc: "asc",
    orderByColumn: "tag_code",
    resolutionId: "",
    mType: [0, 1, 2, 3],
  };
  keyword.value = "";
  getList();
};
const sorterChange = (columnName: string, asc: string) => {
  query.value.isAsc = asc.replace("end", "");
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
  form.value.modal = true;
};

const filterChange = (dataIndex: string, filteredValues: string[]) => {
  if (dataIndex === "resolutionDesc") {
    dataIndex = "resolutionId";
  }
  query.value.pageNum = 1;
  query.value[dataIndex] = filteredValues[0];
  getList();
};

/**
 * 注释: 下发
 *
 * */
const send = (item: Tag) => {
  showDispatch.value = true;
  deviceForm.value = item;
};

const copy = (text: string) => {
  copyText(text);
};
</script>

<style scoped lang="scss">
.highlight {
  background-color: #fc0000;
  color: white;
}

.search-input {
  width: 400px;
  input {
    width: 300px;
    border: 2px solid #111;
    border-radius: 20px;
    text-align: center;
    color: #333;
    line-height: 36px;
  }
  button {
    border: none;
    width: 60px;
  }
}
.x-table {
  padding: 20px;
  background-color: #f2f3f5;
}
.condition {
  width: 100%;
  left: 0;
  top: calc(100% + 8px);
  padding: 16px;
  height: fit-content;
  box-shadow: 0 0 5px #80808069;
  z-index: 1000;
  border-radius: 12px;
  background-color: white;
}
</style>
