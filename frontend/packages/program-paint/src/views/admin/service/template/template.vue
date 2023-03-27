<template>
  <div class="p-16">
    <div class="flex justify-between">
      <a-button
        size="small"
        status="danger"
        :disabled="selectedKeys.length === 0"
        >批量删除</a-button
      >
      <a-button
        size="small"
        :disabled="selectedKeys.length !== 1"
        @click="editTemplate"
      >
        编辑模板
      </a-button>
    </div>
    <a-divider />
    <a-table
      column-resizable
      :bordered="{ cell: true }"
      :columns="columns"
      :data="data"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      ellipse
      row-key="templateName"
    >
      <template #imgSrc="{ rowIndex }">
        <a-image :width="100" :src="data[rowIndex].imgSrc"></a-image>
      </template>
      <template #td> </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
const router = useRouter();
const rowSelection = ref({
  showCheckedAll: true,
  type: "checkbox",
  onlyCurrent: false,
});

function editTemplate() {
  router.push({
    path: "/paint",
  });
}
const selectedKeys = ref([]);
const columns = [
  // {
  //   title: "templateId",
  //   dataIndex: "templateId",
  //   width: 120,
  // },
  {
    title: "templateName",
    dataIndex: "templateName",
    slotName: "templateName",
    width: 200,
    ellipsis: true,
    tooltip: true,
    // sortable: {
    //   sortDirections: ["ascend"],
    // },
  },
  // {
  //   title: "templateResolution",
  //   dataIndex: "templateResolution",
  // },
  // {
  //   title: "templateColor",
  //   dataIndex: "templateColor",
  // },
  // {
  //   title: "templateData",
  //   dataIndex: "templateData",
  // },
  {
    title: "imgSrc",
    dataIndex: "imgSrc",
    slotName: "imgSrc",
  },
  {
    title: "scale",
    dataIndex: "scale",
  },
  // {
  //   title: "deptId",
  //   dataIndex: "deptId",
  // },
  // {
  //   title: "resolution",
  //   dataIndex: "resolution",
  // },
  {
    title: "resolutionDesc",
    dataIndex: "resolutionDesc",
  },
  {
    title: "resolutionWidth",
    dataIndex: "resolutionWidth",
  },
  {
    title: "resolutionHeight",
    dataIndex: "resolutionHeight",
  },
];
const data = ref([] as Array<any>);
onMounted(() => {
  listTemplate().then((res) => {
    data.value = res.rows;
  });
});
</script>

<style lang="scss" scoped></style>
