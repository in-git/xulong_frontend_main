<template>
  <div>
    <a-card :title="tc['搜索']">
      <a-form :model="{}" auto-label-width>
        <a-row>
          <!-- <a-col :span="8">
            <a-form-item :label="t['基站编码']">
              <a-input
                v-model.trim="stationQuery.stationNum"
                style="width: fit-content"
                @keydown.enter="emit('search')"
                allow-clear
              ></a-input>
              <a-button @click="emit('search')" type="primary">{{ tc["搜索"] }}</a-button>
            </a-form-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-item :label="t['基站名称']">
              <a-input
                v-model.trim="stationQuery.stationName"
                style="width: fit-content"
                @keydown.enter="emit('search')"
                allow-clear
              ></a-input>
              <a-button @click="emit('search')" type="primary">{{ tc["搜索"] }}</a-button>
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item :label="t['店名']">
          <div class="w-[180px]">
            <StoreSelector @change="emit('search')" v-model="stationQuery.filterId" />
          </div>
        </a-form-item>
        <a-form-item :label="`${t['分配']}`">
          <Allocate />
        </a-form-item>

        <div class="flex justify-between">
          <div class="flex">
            <div v-management>
              <a-button type="primary" @click="openModal">
                {{ tc["新增"] }}
              </a-button>
            </div>

            <a-button @click="getStationList">
              {{ tc["刷新"] }}
            </a-button>
          </div>
          <span v-auth>
            <XDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
          </span>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { delStation } from "@/api/service/station/station";
import { getStationList, selectedKeys, showStation, stationQuery } from "../data";
import { resetForm } from "../form/data";
import Allocate from "./Allocate.vue";
const emit = defineEmits(["search"]);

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
