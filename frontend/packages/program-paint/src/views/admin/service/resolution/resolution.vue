<template>
  <div class="table-container">
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <div>
          <a-button type="primary" @click="newItem">
            {{ tc["新增"] }}
          </a-button>
          <a-popover trigger="click">
            <a-button
              v-auth="userInfo"
              class="ml-4 px-6"
              type="text"
              :disabled="selectedKeys.length !== 1"
            >
              导出编码
              <template #icon> <IconExport /> </template>
            </a-button>
            <template #content>
              <a-input-number
                v-model="exportConfig.count"
                :max="1000000"
                placeholder="请输入数量"
                class="mb-8"
              >
              </a-input-number>
              <a-button long type="primary" @click="exportCodes">确定</a-button>
            </template>
          </a-popover>
        </div>
        <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
      </div>
    </a-card>
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        size="medium"
        page-position="bottom"
        :columns="watchColumn"
        :loading="loading"
        column-resizable
        :data="tableData"
        :row-selection="rowSelection"
        row-key="resolutionId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true
        }"
        @cell-click="selectItem"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
      >
        <template #toRotate="{ record }">
          <div>
            <IconCheck v-if="record.toRotate == '1'" style="color: green"></IconCheck>
            <IconClose v-else style="color: red"></IconClose>
          </div>
        </template>
        <template #color="{ record }">
          <a-tag>
            {{ deviceColorList[record.color]?.label }}
          </a-tag>
        </template>
        <template #mode="{ record }">
          <a-tag>
            {{ t[modeOptions[record.mode]?.label] }}
          </a-tag>
        </template>
        <template #optional="{ record }">
          <div class="flex gc-4 justify-center">
            <a-link @click="editItem(record)">
              {{ tc["编辑"] }}
            </a-link>
            <InDelete @ok="delByIds(record.resolutionId)">
              {{ tc["删除"] }}
            </InDelete>
          </div>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:visible="showModal" :title="t['操作']" :footer="false">
      <a-form :model="formModal" layout="vertical" @submit="save">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-form-item
              :rules="{ required: true, message: tc['校验失败'] }"
              field="width"
              :label="t['宽度']"
            >
              <a-input-number v-model="formModal.width" :max="2000" :min="50" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item
              :rules="{ required: true, message: tc['校验失败'] }"
              field="height"
              :label="t['高度']"
            >
              <a-input-number v-model="formModal.height" :max="2000" :min="50" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item field="code" :label="t['Code']">
              <a-input v-model="formModal.code" :max-length="2" :max="2000" :min="50" />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item
              field="dpi"
              :rules="{ required: true, message: tc['校验失败'] }"
              label="DPI"
            >
              <a-input-number v-model="formModal.dpi" :min="50" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item
              field="color"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['颜色']"
            >
              <a-radio-group v-model="formModal.color" :min="50">
                <a-radio v-for="(item, key) in deviceColorList" :key="key" :value="item.value">
                  {{ item.label }}
                </a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item
              field="color"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['设备']"
            >
              <a-select v-model="formModal.mode" :min="50">
                <a-option v-for="(item, key) in modeOptions" :key="key" :value="item.value">
                  {{ t[item.label] }}
                </a-option>
              </a-select>
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item
              field="scale"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['缩放']"
            >
              <a-input-number v-model="formModal.scale" :max="3" :min="0" :step="0.1" />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item
              field="toRotate"
              :label="t['旋转']"
              :rules="{ required: true, message: tc['校验失败'] }"
            >
              <a-radio-group v-model="formModal.toRotate" :options="rotateOptions"></a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item field="description" :label="t['描述']">
              <a-textarea v-model="formModal.description" :max-length="40"></a-textarea>
            </a-form-item>
          </a-col>
        </a-row>
        <a-divider />
        <a-form-item>
          <div class="text-right w-100">
            <a-button html-type="submit" type="primary">
              {{ tc["保存"] }}
            </a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import {
  addResolution,
  delResolution,
  exportCode,
  listResolution,
  updateResolution
} from "@/api/service/resolution/resolution";
import { IResolution } from "@/api/service/resolution/types";
import { deviceColorList } from "@/data/system/selection";
import useTableConfig from "@/hook/useTableConfig";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { getUserInfo } from "@/store/modules/user/utils";
import { getResult } from "@/utils/form";
import { TableData } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./columns";
import { formModal, resetForm, rotateOptions, showModal } from "./form";

const exportConfig = ref({
  model: "",
  count: 100
});
const userInfo = getUserInfo();
const { rowSelection, selectedKeys, comTableConfig } = useTableConfig(columns);
const t = translate("尺寸管理");
const tc = translate("公共模块");
const tableData = ref([] as Array<IResolution>);
const watchColumn = useTranslateTable("尺寸管理", columns);
const loading = ref(true);
const query = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
  total: 0,
  orderByColumn: "create_time",
  isAsc: "asc"
});

const selectItem = (record: TableData) => {
  exportConfig.value.model = record.code;
  selectedKeys.value = [record.resolutionId];
};

function getList() {
  loading.value = true;
  listResolution({
    pageNum: query.value.pageNum,
    pageSize: query.value.pageSize
  })
    .then((res) => {
      tableData.value = res.rows;
      query.value.total = res.total;
      loading.value = false;
    })
    .catch(() => {
      loading.value = false;
    });
}

const exportCodes = () => {
  exportCode({
    model: exportConfig.value.model,
    count: exportConfig.value.count
  });
};
const modeOptions: any[] = [
  {
    label: "单色",
    value: "0"
  },
  {
    label: "全彩",
    value: "1"
  }
];
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

async function delByIds(id: string) {
  const ids = id ? [id] : selectedKeys.value;
  const result = await delResolution(ids);
  getResult(result, getList, null);
  selectedKeys.value = [];
}

/**
 * 注释: 保存
 *
 * */
const save = async (val: any) => {
  if (!val.errors) {
    let result = null;
    if (formModal.value.resolutionId) {
      result = await updateResolution(formModal.value);
    } else {
      result = await addResolution(formModal.value);
    }
    getResult(result, getList, null);
    showModal.value = false;
  }
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
};
/**
 * 注释: 新增一项
 *
 * */
const newItem = () => {
  resetForm();
  showModal.value = true;
};

/**
 * 注释: 编辑
 *
 * */
const editItem = (item: any) => {
  formModal.value = item;
  showModal.value = true;
};
</script>
