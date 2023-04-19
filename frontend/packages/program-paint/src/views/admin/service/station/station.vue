<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button type="primary" @click="openModal">{{ tc["新增"] }}</a-button>
      </div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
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
      row-key="stationId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #optional="{ record }">
        <div>
          <a-button size="mini" shape="circle" @click="editItem(record)">
            <IconEdit />
          </a-button>
        </div>
      </template>
    </a-table>

    <a-modal
      v-model:visible="form.model"
      :draggable="true"
      :title="t['新建']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form @submit-success="handleSubmit" :model="form" layout="vertical">
        <a-form-item
          field="stationName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['基站名称']"
          message="必填"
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
        <a-form-item
          field="stationId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['基站ID']"
        >
          <a-input v-model="form.stationId" />
        </a-form-item>
        <a-form-item field="stationIp" :label="t['基站IP']">
          <a-auto-complete :data="IPData" v-model="form.stationIp" />
        </a-form-item>
        <a-form-item
          field="mac"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['MAC地址']"
        >
          <a-auto-complete :data="MacData" v-model="form.mac" />
        </a-form-item>
        <a-form-item>
          <a-button type="outline" html-type="submit">{{ t["确定"] }}</a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import {
  listStation,
  delStation,
  addStation,
  updateStation,
} from "@/api/service/station/station";
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { ADDED_MODE, EDITOR_MODE, columns, form, resetForm } from "./form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { getResult } from "@/utils/form";
const watchColumn = useTranslateTable("基站管理", columns);
const t = translate("基站管理");
const tc = translate("公共模块");
const IPData = ["192.168.0.164"];
const MacData = ["46:90:52:5D:32:1E"];
/**
 * todo:编辑模块
 *
 * */
const editItem = (item: Station) => {
  form.value = {
    ...item,
    model: true,
    type: EDITOR_MODE,
  };
};
/**
 * todo:提交校验
 *
 * */
const handleSubmit = async (val: any) => {
  if (form.value.stationId) {
    const res = await updateStation(form.value);
    getResult(res, getList, tableData.value);
  } else {
    const res = await addStation(form.value);
    getResult(res, getList, tableData.value);
  }
};
/**
 * todo:
 *
 * */
const openModal = () => {
  resetForm();
  form.value.type = ADDED_MODE;
  form.value.model = true;
};
const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<Station>);

function getList() {
  listStation({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
  }).then((res) => {
    tableData.value = res.rows;
    tableConfig.value.total = res.total;
  });
}

/**
 * todo: 添加基站
 *
 * */
const addAStation = () => {};
onMounted(() => {
  getList();
});
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}

function delByIds() {
  delStation(selectedKeys.value).then((res) => {
    if (res.code === 200) {
      success();
    }
  });
}

function success() {
  getList();
}
</script>

<style lang="scss" scoped></style>
