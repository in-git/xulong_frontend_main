<template>
  <div class="table-container">
    <a-card
      :bordered="false"
      :body-style="{ padding: '0 12px' }"
      :header-style="{ padding: '0 12px' }"
    >
      <template #title> 素材审核 </template>
      <TableHead />
      <a-table
        v-model:selected-keys="reviewKeys"
        table-layout-fixed
        :data="reviewData.data"
        :loading="reviewData.loading"
        :columns="formatColumns(columns)"
        :bordered="false"
        row-key="resId"
        :row-selection="{
          selectedRowKeys: reviewKeys,
          showCheckedAll: true
        }"
        :pagination="{
          pageSize: reviewQuery.pageSize,
          total: reviewQuery.total,
          current: reviewQuery.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true
        }"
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
        <template #uri="{ record }">
          <img :src="record.uri" height="80" alt="" />
        </template>
        <template #status="{ record }">
          <a-badge :color="getStatus(record.status).color"></a-badge>
          {{ getStatus(record.status).title }}
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import columns from "../data/columns";
import { allow, delLibrary, getLibraryList } from "../data/curd";
import TableHead from "./table-head/TableHead.vue";

import { reviewData, reviewKeys, reviewQuery } from "../data/data";
import { reviewStatusList } from "../data/options";
import { reasonForm, showRejectModal } from "./reject-form/data";

onMounted(() => {
  getLibraryList();
});
const reject = (id: string) => {
  reasonForm.value.resId = id;
  showRejectModal.value = true;
};
const getStatus = (status: string) => {
  return reviewStatusList[Number(status)];
};
</script>

<style lang="scss" scoped>
.table-container {
  height: 100%;
  background-color: white;
  padding: 12px;
  ::v-deep(.arco-card-header) {
    border: none;
  }
}
</style>
./reject-form/data
