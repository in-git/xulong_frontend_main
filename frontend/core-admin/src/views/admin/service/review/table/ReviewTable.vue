<template>
  <div class="review-table">
    <TableHead />
    <SystemTable
      v-model:selectedKeys="reviewKeys"
      v-model:query="reviewQuery"
      :columns="columns"
      :table="reviewData"
      :reload="getLibraryList"
    >
      <template #optional="{ record }">
        <a-dropdown-button size="mini" @click.stop="allow(record.resId)">
          通过
          <template #content>
            <a-menu style="width: 120px">
              <a-menu-item @click="delLibrary(record.resId)"> 删除 </a-menu-item>
              <a-menu-item @click="reject(record.resId)"> 驳回 </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown-button>
      </template>
      <template #status="{ record }">
        <a-badge :color="getStatus(record.status).color"></a-badge>
        {{ getStatus(record.status).title }}
      </template>
    </SystemTable>
    <RejectVue></RejectVue>
  </div>
</template>

<script setup lang="ts">
import SystemTable from "@/views/admin/components/SystemTable.vue";
import { onMounted } from "vue";
import columns from "../data/columns";
import { allow, delLibrary, getLibraryList } from "../data/curd";
import { reviewData, reviewKeys, reviewQuery } from "../data/data";
import { statusList } from "../data/options";
import { reasonForm, showRejectModal } from "./data";
import RejectVue from "./Reject.vue";
import TableHead from "./TableHead.vue";

onMounted(() => {
  getLibraryList();
});
const reject = (id: string) => {
  reasonForm.value.resId = id;
  showRejectModal.value = true;
};
const getStatus = (status: string) => {
  return statusList[Number(status)];
};
</script>

<style lang="scss" scoped></style>
