<template>
  <div>
    <a-tabs v-model:active-key="type" @tab-click="clear">
      <a-tab-pane :key="DeviceTypeEnum.GROUP" :title="tc['请选择分组']">
        <device-group v-model="groups"></device-group>
      </a-tab-pane>
      <a-tab-pane :key="DeviceTypeEnum.CUSTOM" :title="tc['请选择设备']">
        <device-selector v-model="objects"></device-selector>
      </a-tab-pane>
      <a-tab-pane :key="DeviceTypeEnum.ALL" :title="tc['全部设备']">
        <div class="text-center">{{ tc["已选择全部设备"] }}</div>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { DeviceTypeEnum } from "@/enum/system.enum";

const type = defineModel<DeviceTypeEnum>("type");
const tc = translate("公共模块");
const objects = defineModel<string[]>("objects");
const visible = defineModel<boolean>();
const groups = ref<string[]>([]);
const clear = () => {
  objects.value = [];
  groups.value = [];
};

watch(
  visible,
  () => {
    clear();
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style lang="scss" scoped></style>
