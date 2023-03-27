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
        <a-button
          size="small"
          :disabled="selectedKeys.length !== 1"
          @click="drawTemplate"
        >
          绘制
        </a-button>
      </div>
      <a-button
        size="small"
        status="danger"
        :disabled="selectedKeys.length === 0"
        >批量删除
      </a-button>
    </div>
    <a-divider />
    <a-table
      column-resizable
      hoverable
      stripe
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="initColums()"
      :data="data"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      ellipse
      row-key="templateId"
    >
      <template #imgSrc="{ rowIndex }">
        <a-image :width="100" :src="data[rowIndex].imgSrc"></a-image>
      </template>
    </a-table>

    <a-modal draggable v-model:visible="updateModel.visible">
      <template #title> Title </template>
      <a-form :model="form" @submit="saveOrUpdate">
        <a-form-item field="name" label="模板名">
          <a-input v-model="form.templateName" />
        </a-form-item>
        <a-form-item>
          <a-button long type="primary" html-type="submit">保存</a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { initColums } from "./colums";
const router = useRouter();
const rowSelection = ref({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});

const updateModel = ref({
  visible: false,
});
const form = ref<ITemplate>({
  templateId: "",
  templateName: "",
  templateResolution: "",
  templateColor: "",
  templateData: null,
  imgSrc: "",
  scale: 0,
  deptId: "",
  resolution: {
    resolutionId: "",
    width: 0,
    height: 0,
    description: "",
    dpi: 0,
    scale: 0,
    toRotate: 0,
  },
  resolutionDesc: "",
  resolutionWidth: 0,
  resolutionHeight: 0,
});
/* 编辑模板 */
function editTemplate() {
  console.log(selectedKeys.value);

  updateModel.value.visible = true;
}
/* 已经选择的值 */
const selectedKeys = ref([]);

const data = ref([] as Array<any>);
onMounted(() => {
  listTemplate().then((res) => {
    data.value = res.rows;
    console.log(data.value);
  });
});

// 绘制模板
function drawTemplate() {
  router.push({
    path: "/paint",
  });
}

/* 添加新的模板 */
function addNew() {
  updateModel.value.visible = true;
  resetForm();
}

function resetForm() {
  form.value = {
    templateId: "",
    templateName: "",
    templateResolution: "",
    templateColor: "",
    templateData: null,
    imgSrc: "",
    scale: 0,
    deptId: "",
    resolution: {
      resolutionId: "",
      width: 0,
      height: 0,
      description: "",
      dpi: 0,
      scale: 0,
      toRotate: 0,
    },
    resolutionDesc: "",
    resolutionWidth: 0,
    resolutionHeight: 0,
  };
}
/* 保存或者更新 */
function saveOrUpdate() {}
</script>

<style lang="scss" scoped></style>
