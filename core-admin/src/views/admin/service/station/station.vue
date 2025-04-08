<template>
  <div class="table-container">
    <Filter @search="searchStation" v-model:show-allocated-modal="showAllocatedModal" />
    <StationTable></StationTable>
    <a-modal
      v-model:visible="showStation"
      :draggable="true"
      :title="t['操作']"
      :footer="false"
      :mask-closable="false"
      width="800px"
    >
      <StationForm />
    </a-modal>
    <a-modal v-model:visible="showAllocatedModal" :title="t['入库']" :footer="false">
      <StorageTranslate v-bind="translateProps" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import StorageTranslate from "@/views/admin/service/lcd-device/bulk-options/StorageTranslate.vue";
import { getStationList, resetQuery, showStation, searchStation } from "./data";
import StationForm from "./form/Form.vue";
import { resetForm } from "./form/data";
import StationTable from "./table/Table.vue";

import Filter from "./Filter.vue";

const t = translate("基站管理");
const showAllocatedModal = ref(false);

/* 转移，入库 */
const translateProps = {
  upload: {
    migration: "/station/station/shift/xlsx",
    storage: "/station/station/warehouse/xlsx"
  },
  download: {
    migration: "/station/station/shift/xlsx",
    storage: "/station/station/warehouse/xlsx"
  }
};

onMounted(() => {
  getStationList();
});

onUnmounted(() => {
  resetForm();
  resetQuery();
});
</script>

<style scoped lang="scss"></style>
