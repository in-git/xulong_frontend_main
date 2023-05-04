<template>
  <div class="p-16">
    <div class="flex justify-between">
      <a-button type="primary" @click="newItem">新增</a-button>
      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="initColums()"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="resolutionId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #toRotate="{ record }">
        <a-tag :color="filterBoolean(record.toRotate == '1', '', 'green')">
          {{ filterBoolean(record.toRotate == "1", "未旋转", "已旋转") }}
        </a-tag>
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" shape="circle" @click="editItem(record)">
            <IconEdit />
          </a-button>
          <InDelete
            size="mini"
            shape="circle"
            @ok="delByIds(record.resolutionId)"
          >
            <IconDelete />
          </InDelete>
        </div>
      </template>
    </a-table>
    <a-modal v-model:visible="formModal.show" title="操作" :footer="false">
      <a-form :model="formModal" @submit="save" size="mini">
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="width"
          label="宽度"
        >
          <a-input-number :max="2000" v-model="formModal.width" :min="50" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="height"
          label="高度"
        >
          <a-input-number :max="2000" v-model="formModal.height" :min="50" />
        </a-form-item>
        <a-form-item
          field="dpi"
          label="dpi"
          :rules="{ required: true, message: tc['校验失败'] }"
        >
          <a-input-number v-model="formModal.dpi" :min="50" />
        </a-form-item>
        <a-form-item
          field="scale"
          label="缩放"
          :rules="{ required: true, message: tc['校验失败'] }"
        >
          <a-input-number
            v-model="formModal.scale"
            :max="3"
            :min="0.5"
            :step="0.1"
          />
        </a-form-item>
        <a-form-item
          field="scale"
          label="旋转"
          :rules="{ required: true, message: tc['校验失败'] }"
        >
          <a-select
            :options="rotateOptions"
            v-model="formModal.toRotate"
          ></a-select>
        </a-form-item>
        <a-form-item
          field="scale"
          label="尺寸"
          :rules="{ required: true, message: tc['校验失败'] }"
        >
          <a-input-number
            v-model="formModal.description"
            :max="40"
            :min="0.5"
            :step="0.1"
          ></a-input-number>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit">保存</a-button>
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
import translate from "@/hook/useTranslate";
import { getBoolean } from "@/data/system/status";
import { filterBoolean } from "@/utils/utils";
const { tableConfig, rowSelection, selectedKeys, comTableConfig, initColums } =
  useTableConfig(columns);
const tc = translate("公共模块");
const tableData = ref([] as Array<IResolution>);

function getList() {
  listResolution({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
    tableConfig.value.total = res.total;
    console.log(res);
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
