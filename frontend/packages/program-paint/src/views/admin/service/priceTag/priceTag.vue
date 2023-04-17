<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button type="primary" @click="openModal">新增</a-button>
        <a-button type="outline" @click="updateAll">更新</a-button>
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
      row-key="tagId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #imgSrc="{ rowIndex, record }">
        <a-image :src="record.imgSrc" width="100" height="45"></a-image>
      </template>
      <template #bindMode="{ rowIndex, record }">
        <a-switch disabled v-model:model-value="record.bindMode"></a-switch>
      </template>
    </a-table>

    <!-- 模态框 -->
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="t['新建']"
      :footer="false"
    >
      <a-form :model="form" auto-label-width>
        <a-form-item
          field="stationId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['基站ID']"
        >
          <a-input v-model="form.tagId" />
        </a-form-item>
        <a-form-item
          field="stationId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['价签分辨率']"
        >
          <a-select :options="ratioList" v-model="form.tagResolution"></a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns, form } from "./form";
import { Tag } from "@/api/service/priceTag/types";
import { listPriceTag, delPriceTag } from "@/api/service/priceTag/priceTag";
import { Message, SelectOption } from "@arco-design/web-vue";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { listResolution } from "@/api/service/device/device";
import { IResolution } from "@/api/service/resolution/resolution";
const t = translate("基站管理");
const tc = translate("公共模块");
const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const tableData = ref([] as Array<Tag>);
const watchColumn = useTranslateTable("价签管理", columns);
const ratioList = ref<Array<SelectOption>>([]);
listResolution().then((res) => {
  ratioList.value = res.rows.map((item) => {
    return {
      label: item.description,
      value: item.resolutionId,
    };
  });
});
/* 获取价签列表 */
function getList() {
  listPriceTag({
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
function updateAll() {}
async function delByIds() {
  const result = await delPriceTag(selectedKeys.value);
  if (result.code === 200) {
    Message.success("操作成功");
    getList();
  }
}

/* 打开模态框 */
const openModal = () => {
  form.value.modal = true;
};
</script>

<style lang="scss" scoped></style>
