<template>
  <div>
    <x-collapse expand title="基本配置" class="px-4">
      <x-list-item>
        <x-complex-input
          title="宽"
          :disabled="!stageConfig.customSize"
          @onChange="changeWidth"
          :value="w"
        ></x-complex-input>
        <x-complex-input
          title="高"
          v-model:value="stageConfig.h"
          :disabled="!stageConfig.customSize"
        ></x-complex-input>
        <x-checkbox
          title="自定义"
          v-tooltip.top="'使用自定义属性将无法预览'"
          v-model:value="stageConfig.customSize"
        ></x-checkbox>
        <!-- 是否显示标尺 -->
        <x-checkbox
          title="显示标尺"
          v-model:value="stageConfig.showRule"
        ></x-checkbox>
      </x-list-item>

      <x-list-item>
        <!-- 选择尺寸 -->
        <x-dropdown :list="list" v-model:value="value"></x-dropdown>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { stageConfig } from "@/store/stage";
import { onMounted, ref } from "vue";
const value = ref(0);
var w = ref(0);
onMounted(() => {
  w.value = stageConfig.value.w;
});
/* 对输入的宽度进行校验 */
const changeWidth = (value: number) => {
  if (value <= 100 || value > 1500) {
    return;
  }
  stageConfig.value.w = value;
};
const list = ref([
  {
    title: "尺寸A",
    value: 0,
  },
  {
    title: "尺寸B",
    value: 1,
  },
]);
</script>

<style lang="scss" scoped></style>
