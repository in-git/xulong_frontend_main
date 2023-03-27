<template>
  <div class="p-16">
    <a-table
      column-resizable
      :bordered="{ cell: true }"
      :columns="columns"
      :data="data"
      :row-selection="rowSelection"
      ellipse
    >
      <template #imgSrc="{ rowIndex }">
        <a-image :width="100" :src="data[rowIndex].imgSrc"></a-image>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { onMounted, reactive, ref } from "vue";

const rowSelection = ref({
  showCheckedAll: true,
  selectedRowKeys: [],
  type: "checkbox",
});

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
