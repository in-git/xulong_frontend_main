<template>
  <div class="table-container">
    <div class="flex justify-between">
      <a-button type="primary" @click="newItem" size="mini">
        {{ tc["新增"] }}
      </a-button>
      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :loading="loading"
      column-resizable
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
      row-key="resolutionId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #toRotate="{ record }">
        <a-tag :color="filterBoolean(record.toRotate == '1', '', 'green')">
          {{ filterBoolean(record.toRotate == "1", t["否"], t["是"]) }}
        </a-tag>
      </template>
      <template #color="{ record }">
        <a-tag>
          {{ deviceColorList[record.color].title }}
        </a-tag>
      </template>
      <template #mode="{ record }">
        <a-tag>
          {{ modeOptions[record.mode].label }}
        </a-tag>
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" @click="editItem(record)">
            {{ tc["编辑"] }}
          </a-button>
          <InDelete size="mini" @ok="delByIds(record.resolutionId)">
            {{ tc["删除"] }}
          </InDelete>
        </div>
      </template>
    </a-table>
    <a-modal
      v-model:visible="showModal"
      :title="t['操作']"
      :footer="false"
    >
      <a-form :model="formModal" @submit="save" size="mini" layout="vertical">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-form-item
              :rules="{ required: true, message: tc['校验失败'] }"
              field="width"
              :label="t['宽度']"
            >
              <a-input-number :max="2000" v-model="formModal.width" :min="50" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item
              :rules="{ required: true, message: tc['校验失败'] }"
              field="height"
              :label="t['高度']"
            >
              <a-input-number
                :max="2000"
                v-model="formModal.height"
                :min="50"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item field="code" :label="t['Code']">
              <a-input
                :max-length="2"
                :max="2000"
                v-model="formModal.code"
                :min="50"
              />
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
              label="颜色"
            >
              <a-select
                v-model="formModal.color"
                :options="deviceColorList"
                :min="50"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item
              field="color"
              :rules="{ required: true, message: tc['校验失败'] }"
              label="设备"
            >
              <a-select
                v-model="formModal.mode"
                :options="modeOptions"
                :min="50"
              />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item
              field="scale"
              :rules="{ required: true, message: tc['校验失败'] }"
              :label="t['缩放']"
            >
              <a-input-number
                v-model="formModal.scale"
                :max="3"
                :min="0.5"
                :step="0.1"
              />
            </a-form-item>
          </a-col>

          <a-col :span="12">
            <a-form-item
              field="toRotate"
              :label="t['旋转']"
              :rules="{ required: true, message: tc['校验失败'] }"
            >
              <a-select
                :options="rotateOptions"
                v-model="formModal.toRotate"
              ></a-select>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item field="description" :label="t['描述']">
              <a-textarea
                v-model="formModal.description"
                :max-length="40"
              ></a-textarea>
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
  IResolution,
  delResolution,
  listResolution,
  addResolution,
  updateResolution,
} from "@/api/service/resolution/resolution";
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./columns";
import { getResult } from "@/utils/form";
import { formModal, resetForm, rotateOptions,showModal } from "./form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { filterBoolean } from "@/utils/utils";
import { deviceColorList } from "@/data/system/selection";
const { rowSelection, selectedKeys, comTableConfig } = useTableConfig(columns);
const t = translate("尺寸管理");
const tc = translate("公共模块");
const tableData = ref([] as Array<IResolution>);
const watchColumn = useTranslateTable("尺寸管理", columns);
const loading = ref(true);
const query = ref({
  pageSize: 10,
  pageNum: 1,
  total: 0,
});
function getList() {
  listResolution({
    pageNum: query.value.pageNum,
    pageSize: query.value.pageSize,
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

const modeOptions = [
  {
    label: "单色",
    value: 0,
  },
  {
    label: "全彩",
    value: 1,
  },
];
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

async function delByIds(id: string) {
  let ids = id ? [id] : selectedKeys.value;
  const result = await delResolution(ids);
  getResult(result, getList, formModal.value);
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
    getResult(result, getList, formModal.value);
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
