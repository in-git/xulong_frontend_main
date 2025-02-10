<template>
  <div v-auth>
    <a-button-group>
      <a-button @click="recycleDevice" :disabled="selectedKeys.length <= 0">
        {{ tc["回收"] }}
      </a-button>
      <a-popover :title="tc['选择门店']" trigger="click" placement="bottom">
        <a-button :disabled="selectedKeys.length === 0">{{ tc["部分转移"] }}</a-button>
        <template #content>
          <a-card>
            <StoreSelector v-model="targetStore" mode="list"></StoreSelector>
            <a-divider></a-divider>
            <div class="text-right">
              <a-button type="primary" @click="translateDevice">{{ tc["确定"] }}</a-button>
            </div>
          </a-card>
        </template>
      </a-popover>
      <a-popover position="bl" trigger="click">
        <a-button> {{ tc["整店转移"] }} </a-button>
        <template #content>
          <div class="min-h-[300px]">
            <StoreTranslate class="h-full" v-model:to="to" v-model:from="from" />
            <div class="text-right">
              <a-button type="primary" @click="translateData">{{ tc["确定"] }}</a-button>
            </div>
          </div>
        </template>
      </a-popover>
    </a-button-group>
  </div>
</template>

<script setup lang="ts">
import { recoverStation, shiftStation, shiftStationByStore } from "@/api/service/station/station";
import { resp } from "@/utils/form";
import { selectedKeys } from "../data";
import StoreTranslate from "@/components/selector/StoreTranslate.vue";

const tc = translate("公共模块");
const to = ref<string>();
const from = ref<string>();
const targetStore = ref<string>();
const recycleDevice = () => {
  resp(recoverStation, selectedKeys.value);
};

const translateDevice = () => {
  resp(shiftStation, {
    list: selectedKeys.value,
    to: targetStore.value
  });
};

const translateData = () => {
  resp(shiftStationByStore, from.value, to.value);
};
</script>

<style lang="scss" scoped></style>
