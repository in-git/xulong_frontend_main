<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button type="primary" @click="openModal">新增</a-button>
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
    >
      <a-form :model="form" @submit="handleSubmit" layout="vertical">
        <a-form-item
          field="stationName"
          :rules="{ required: true }"
          :label="t['基站名称']"
        >
          <a-input v-model="form.stationName" />
        </a-form-item>
        <a-form-item
          field="stationNum"
          :rules="{ required: true }"
          :label="t['基站编码']"
        >
          <a-input v-model="form.stationNum" />
        </a-form-item>
        <a-form-item
          field="stationId"
          :rules="{ required: true }"
          :label="t['基站ID']"
        >
          <a-input v-model="form.stationId" />
        </a-form-item>
        <a-form-item field="stationIp" :label="t['基站IP']">
          <a-input v-model="form.stationIp" />
        </a-form-item>
        <a-form-item
          field="mac"
          :rules="{ required: true }"
          :label="t['MAC地址']"
        >
          <a-input v-model="form.mac" />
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
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { ADDED_MODE, EDITOR_MODE, columns, form, resetForm } from "./form";
import translate, { useTranslateTable } from "@/hook/useTranslate";
const watchColumn = useTranslateTable("基站管理", columns);
const t = translate("基站管理");

/**
 * todo:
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
const handleSubmit = () => {
  if (form.value.type === ADDED_MODE) {
    addAStation();
    Message.success("操作成功");
    form.value.model = false;
  } else {
    updateStation(form.value).then((res) => {
      console.log(res);
      getList();
      Message.success("操作成功");
      form.value.model = false;
    });
  }
};
/**
 * todo:
 *
 * */
const openModal = () => {
  resetForm()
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
const addAStation = () => {
  form.value.type = ADDED_MODE;
  form.value.model = false;
  addStation(form.value).then((res) => {
    console.log(res);
  });
};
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
  Message.success("成功删除");
  getList();
}
</script>

<style lang="scss" scoped></style>
