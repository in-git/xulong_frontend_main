<template>
  <div class="p-16">
    <div class="flex justify-between">
      <a-button type="primary" @click="newItem" size="mini">
        {{ t["新增"] }}
      </a-button>
      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="resolutionId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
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
      v-model:visible="formModal.show"
      :title="t['操作']"
      :footer="false"
    >
      <a-form :model="formModal" @submit="save" size="mini">
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="width"
          :label="t['宽度']"
        >
          <a-input-number :max="2000" v-model="formModal.width" :min="50" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="height"
          :label="t['高度']"
        >
          <a-input-number :max="2000" v-model="formModal.height" :min="50" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, maxLength: 2, message: tc['校验失败'] }"
          field="code"
          :label="t['Code']"
        >
          <a-input max-length="2" :max="2000" v-model="formModal.code" :min="50" />
        </a-form-item>
        <a-form-item
          field="dpi"
          :rules="{ required: true, message: tc['校验失败'] }"
          label="DPI"
        >
          <a-input-number v-model="formModal.dpi" :min="50" />
        </a-form-item>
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
        <a-form-item field="description" :label="t['描述']">
          <a-input
            v-model="formModal.description"
            :max="40"
            :min="0.5"
            :step="0.1"
          ></a-input>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit">{{ tc["保存"] }}</a-button>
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
import { formModal, resetForm, rotateOptions } from "./form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { filterBoolean } from "@/utils/utils";
const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const t = translate("尺寸管理");
const tc = translate("公共模块");
const tableData = ref([] as Array<IResolution>);
const watchColumn = useTranslateTable("尺寸管理", columns);
function getList() {
  listResolution({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
    tableConfig.value.total = res.total;
  });
}

onMounted(() => {
  getList();
});
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}

async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delResolution(ids);
  getResult(result, getList, formModal.value);
  selectedKeys.value = [];
}

/**
 * todo: 保存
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

/**
 * todo: 新增一项
 *
 * */
const newItem = () => {
  resetForm();
  formModal.value.show = true;
};

/**
 * todo: 编辑
 *
 * */
const editItem = (item: any) => {
  formModal.value = item;
  formModal.value.show = true;
};
</script>
