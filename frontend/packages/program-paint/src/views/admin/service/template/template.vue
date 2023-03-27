<template>
  <div>
    <a-table
      column-resizable
      :bordered="{ cell: true }"
      :columns="columns"
      :data="data"
      :row-selection="rowSelection"
    >
      <template #imgSrc="{ rowIndex }">
        <a-image :width="100" :src="data[rowIndex].imgSrc"></a-image>
      </template>

      <template #templateName="{ rowIndex }">
        <div class="inline-flex">
          <a-input size="mini" v-model="data[rowIndex].templateName" />
          <a-button size="mini" shape="circle">
            <icon-save />
          </a-button>
        </div>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { onMounted, ref } from "vue";

const rowSelection = ref({
  showCheckedAll: true,
  selectedRowKeys: [],
  type: "checkbox",
});
const columns = [
  {
    title: "templateId",
    dataIndex: "templateId",
    width: 120,
    show: false,
  },

  {
    title: "templateName",
    dataIndex: "templateName",
    slotName: "templateName",
    sortable: {
      sortDirections: ["ascend"],
    },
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
const data = ref();
onMounted(() => {
  listTemplate().then((res) => {
    data.value = res.rows;
    console.log(data.value);
  });
});
</script>

<style lang="scss" scoped></style>
