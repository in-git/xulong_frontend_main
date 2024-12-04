<template>
  <div v-auth>
    <a-button-group>
      <a-button @click="recycleDevice"> {{ tc["回收"] }} </a-button>
      <a-popover :title="tc['选择门店']" trigger="click" placement="bottom">
        <a-button>{{ tc["部分转移"] }}</a-button>
        <template #content>
          <a-card>
            <StoreSelector v-model="targetStore" :multiple="false"></StoreSelector>
            <a-divider></a-divider>
            <div class="text-right">
              <a-button type="primary" @click="translateDevice">{{ tc["确定"] }}</a-button>
            </div>
          </a-card>
        </template>
      </a-popover>
      <a-popover position="br" trigger="click">
        <a-button> {{ tc["整店转移"] }} </a-button>
        <template #content>
          <StoreTranslate v-model:to="to" v-model:from="from" />
          <a-divider></a-divider>
          <div class="text-right">
            <a-button type="primary" @click="translateData">{{ tc["确定"] }}</a-button>
          </div>
        </template>
      </a-popover>
    </a-button-group>
  </div>
</template>

<script setup lang="ts">
import { recoverStation, shiftStation, shiftStationByStore } from "@/api/service/station/station";
import { resp } from "@/utils/form";
import { selectedKeys } from "../../goods/data/table";

const tc = translate("公共模块");
const to = ref<string[]>([]);
const from = ref<string[]>([]);
const targetStore = ref<string[]>([]);
const recycleDevice = () => {
  resp(recoverStation, selectedKeys.value);
};

const translateDevice = () => {
  resp(shiftStation, {
    list: selectedKeys.value,
    to: targetStore.value[0]
  });
};

const translateData = () => {
  resp(shiftStationByStore, from.value[0], to.value[0]);
};
</script>

<style lang="scss" scoped></style>
