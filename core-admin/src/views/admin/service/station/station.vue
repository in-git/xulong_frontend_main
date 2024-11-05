<template>
  <div class="table-container">
    <a-form auto-label-width :model="{}">
      <a-form-item :label="t['基站名称']">
        <a-input
          v-model="stationQuery.stationName"
          style="width: fit-content"
          @keydown.enter="getStationList"
        ></a-input>
      </a-form-item>
    </a-form>
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button v-auth type="primary" @click="openModal">
            {{ tc["新增"] }}
          </a-button>
          <a-button @click="getStationList">
            {{ tc["刷新"] }}
          </a-button>
          <div class="flex align-center">
            <Scope v-model="stationQuery.scope" @change="getStationList" />
          </div>
        </div>
        <div class="flex gap-2">
          <Translate />
          <a-button @click="allocate">{{ t["分配"] }}</a-button>
          <span v-auth>
            <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
          </span>
        </div>
      </div>
    </a-card>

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
import { delStation, recoverStation } from "@/api/service/station/station";
import useTableConfig from "@/hook/useTableConfig";

import StorageTranslate from "@/views/admin/components/StorageTranslate.vue";
import { onMounted, ref, onUnmounted } from "vue";
import InDelete from "../../components/InDelete.vue";
import { getStationList, resetQuery, showStation, stationQuery } from "./data";
import StationForm from "./form/Form.vue";
import { resetForm } from "./form/data";
import StationTable from "./table/Table.vue";
import { stationColumns } from "./table/data";
import { resp } from "@/utils/form";
import Translate from "./allocate/Translate.vue";

const t = translate("基站管理");
const tc = translate("公共模块");
const showAllocatedModal = ref(false);

const allocate = () => {
  showAllocatedModal.value = true;
};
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

const openModal = () => {
  resetForm();
  showStation.value = true;
};
const { selectedKeys } = useTableConfig(stationColumns);

const delByIds = async (id: string) => {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  await delStation(ids);
  selectedKeys.value = [];
};

onMounted(() => {
  getStationList();
});

onUnmounted(() => {
  resetForm();
  resetQuery();
  console.log("基站");
});
</script>

<style scoped lang="scss"></style>
