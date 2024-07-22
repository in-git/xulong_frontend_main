<template>
  <div>
    <a-table :data="tableData" :columns="columns">
      <template #actions="{ record }">
        <a-button @click="active(record)"> Audit </a-button>
      </template>
      <template #status="{ record }">
        <a-tag>{{ record.status === 0 ? "Yes" : "No" }}</a-tag>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { auditActive, saasMapList } from "@/api/service/audit/audit";
import { IAudit } from "@/api/service/audit/types";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";

const tableData = ref<IAudit[]>([]);

const columns = [
  { title: "UID", dataIndex: "uid" },
  { title: "Platform", dataIndex: "platform" },
  { title: "Extend Params", dataIndex: "extendParams", tootips: true },
  { title: "Status", dataIndex: "status", slotName: "status" },
  {
    title: "Actions",
    slotName: "actions"
  }
];
const getList = () => {
  saasMapList({
    pageNum: 1,
    pageSize: 10,
    total: 0
  }).then((res) => {
    tableData.value = res.rows;
  });
};
onMounted(() => {
  getList();
});

const active = (config: IAudit) => {
  auditActive({
    extendParams: config.extendParams,
    uid: config.uid
  }).then((res) => {
    Message.info(res.msg);
    getList();
  });
};
</script>

<style lang="scss" scoped></style>
