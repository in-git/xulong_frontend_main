<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button size="small" @click="addNew" type="primary"> 添加 </a-button>
        <a-button
          size="small"
          :disabled="selectedKeys.length !== 1"
          @click="editTemplate"
        >
          编辑
        </a-button>
      </div>
      <a-button
        size="small"
        status="danger"
        :disabled="selectedKeys.length === 0"
        @click="delSelectItems"
        >批量删除
      </a-button>
    </div>
    <a-divider />
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="initColums()"
      :data="tableConfig.data"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="templateId"
      @cell-click="selectItem"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
      <template #imgSrc="{ rowIndex }">
        <a-image
          :width="100"
          :height="45"
          :src="tableConfig.data[rowIndex].imgSrc"
        ></a-image>
      </template>
    </a-table>

    <a-modal draggable v-model:visible="modelBox" :footer="false">
      <template #title> Title </template>
      <a-form :model="form" @submit="saveOrUpdate">
        <a-form-item field="templateName" label="模板名">
          <a-input v-model="form.templateName" />
        </a-form-item>
        <a-form-item field="templateColor" label="模板颜色">
          <a-input v-model="form.templateColor" :disabled="true" />
        </a-form-item>
        <a-form-item field="name" label="价签尺寸">
          <a-select v-model="form.templateResolution">
            <a-option v-for="item in resolutionList" :value="item.value">
              {{ item.label }}
            </a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button long type="primary" html-type="submit">保存</a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ITemplate } from "@/api/service/template/types";
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import {
  getResolution,
  tableConfig,
  getTemplateList,
  resolutionList,
} from "./data";
import { initColums } from "./colums";
import { form } from "./form";
import { delTemplate, updateTemplate } from "@/api/service/template/template";
import { getTableConfig } from "@/store/modules/system/system.utils";
import { message } from 'ant-design-vue';
const router = useRouter();
const rowSelection = ref({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});
const modelBox = ref(false);
const comTableConfig = computed(() => {
  return getTableConfig().value;
});
/*  */
function pageChange(index: number) {
  tableConfig.value.current = index;
  getTemplateList();
}
/* 编辑模板 */
function editTemplate() {
  const id = selectedKeys.value[0];
  const item = tableConfig.value.data.find((item) => {
    if (item.templateId == id) {
      return item;
    }
  });
  if (!item) return;
  form.value = item;
  modelBox.value = true;
}
/* 已经选择的值 */
const selectedKeys = ref([]);

onMounted(() => {
  getResolution();
  getTemplateList();
});

/* 添加新的模板 */
function addNew() {
  router.push({
    path: "/paint",
  });
}

/* 保存或者更新 */
function saveOrUpdate() {
  updateTemplate(form.value).then((res) => {
    if (res.code === 200) {
      modelBox.value = false;
      getTemplateList();
      message.info("成功保存")
      selectedKeys.value=[]
    }
  });
}

/* 删除选中的项目 */
async function delSelectItems() {
  const delResult = await delTemplate(selectedKeys.value);
  if (delResult.code === 200) {
    getTemplateList();
  }
}
/* 选择单元格 */
function selectItem(item: ITemplate) {
  console.log(item);
}
</script>

<style lang="scss" scoped></style>
