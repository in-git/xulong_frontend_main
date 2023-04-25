<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button @click="addNew" type="primary"> {{ t["新增"] }} </a-button>
        <a-button :disabled="selectedKeys.length !== 1" @click="editTemplate">
          编辑
        </a-button>
      </div>
      <InDelete @ok="delSelectItems" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider />
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableConfig.data"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="templateId"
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
        />
      </template>
      <template #optional="{ record }">
        <a-button size="mini" shape="circle" @click="draw(record)">
          <IconEdit />
        </a-button>
      </template>
    </a-table>

    <a-modal draggable v-model:visible="modelBox" :footer="false">
      <a-form :model="form" @submit="saveOrUpdate">
        <a-form-item field="templateName" :label="t['模板名称']">
          <a-input v-model="form.templateName" />
        </a-form-item>
        <a-form-item field="templateColor"  :label="t['模板颜色']">
          <a-input v-model="form.templateColor" :disabled="true" />
        </a-form-item>
        <a-form-item field="name" :label="t['分辨率']" >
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
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import {
  getResolution,
  tableConfig,
  getTemplateList,
  resolutionList,
} from "./data";
import { columns } from "./columns";
import { form } from "./form";
import { delTemplate, updateTemplate } from "@/api/service/template/template";
import { getTableConfig } from "@/store/modules/system/system.utils";
import { Message, TableRowSelection } from "@arco-design/web-vue";
import InDelete from "../../components/InDelete.vue";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { ITemplate } from "@/api/service/template/types";
const t = translate("模板模块");
const router = useRouter();
const rowSelection = ref<TableRowSelection>({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});
const modelBox = ref(false);
const comTableConfig = computed(() => {
  return getTableConfig().value;
});
const watchColumn = useTranslateTable("模板模块", columns);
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
      success();
    }
  });
}

/* 删除选中的项目 */
async function delSelectItems() {
  const delResult = await delTemplate(selectedKeys.value);
  if (delResult.code === 200) {
    success();
  }
}

function success() {
  Message.info("操作成功");
  selectedKeys.value = [];
  getTemplateList();
}

/**
 * todo:
 *
 * */
const draw = (item: ITemplate) => {
  router.push({
    path: "/paint",
    query: {
      id: item.templateId,
    },
  });
};
</script>
