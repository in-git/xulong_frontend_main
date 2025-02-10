<template>
  <div>
    <a-card title="搜索">
      <a-form :model="{}" auto-label-width>
        <div class="flex gap-12">
          <div>
            <a-form-item :label="t['基站名称']">
              <a-input
                v-model="stationQuery.stationName"
                style="width: fit-content"
                @keydown.enter="getStationList"
                allow-clear
              ></a-input>
            </a-form-item>
          </div>
          <div>
            <a-form-item :label="t['基站编码']">
              <a-input
                v-model="stationQuery.stationNum"
                style="width: fit-content"
                @keydown.enter="getStationList"
                allow-clear
              ></a-input>
              <a-button @click="getStationList" type="primary">{{ tc["搜索"] }}</a-button>
            </a-form-item>
          </div>
        </div>

        <div class="flex gap-4">
          <div>
            <a-form-item label="范围筛选">
              <Scope class="w-[180px]" v-model="stationQuery.scope" @change="getStationList" />
            </a-form-item>
          </div>
          <a-form-item label="店名">
            <div class="w-[180px]">
              <StoreSelector @change="emit('search')" v-model="stationQuery.storeName" />
            </div>
          </a-form-item>
        </div>
        <a-form-item :label="`${tc['回收']}${t['分配']}`">
          <Translate />
          <a-button @click="allocate">{{ t["分配"] }}</a-button>
        </a-form-item>

        <div class="flex justify-between">
          <div class="flex">
            <a-button v-auth type="primary" @click="openModal">
              {{ tc["新增"] }}
            </a-button>
            <a-button @click="getStationList">
              {{ tc["刷新"] }}
            </a-button>
          </div>
          <span v-auth>
            <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
          </span>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import InDelete from "../../components/InDelete.vue";
import Translate from "./allocate/Translate.vue";
import { stationColumns } from "./table/column";
import { resetForm } from "./form/data";
import { getStationList, resetQuery, showStation, stationQuery } from "./data";
import { delStation } from "@/api/service/station/station";
const { selectedKeys } = useTableConfig(stationColumns);
const emit = defineEmits(["search"]);
const showAllocatedModal = defineModel("showAllocatedModal");

const allocate = () => {
  showAllocatedModal.value = true;
};
const t = translate("基站管理");
const tc = translate("公共模块");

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

const openModal = () => {
  resetForm();
  showStation.value = true;
};
</script>

<style lang="scss" scoped>
.arco-form-item {
}
</style>
