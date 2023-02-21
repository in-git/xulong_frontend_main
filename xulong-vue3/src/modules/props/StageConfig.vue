<template>
  <div>
    <x-collapse expand title="基本配置" class="px-4">
      <x-list-item class="justify-between flex">
        <x-complex-input
          title="宽"
          v-model:value="stageConfig.w"
          disabled
        ></x-complex-input>
        <x-complex-input
          title="高"
          v-model:value="stageConfig.h"
          disabled
        ></x-complex-input>
        <!-- 选择尺寸 -->
        <x-dropdown :list="list" v-model:value="value"></x-dropdown>
      </x-list-item>

      <x-list-item>
        <!-- 是否显示标尺 -->
        <x-checkbox
          title="是否显示标尺"
          v-model:value="stageConfig.showRule"
        ></x-checkbox>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { stageConfig } from "@/store/stage";
import { ref } from "vue";
const value = ref(0);

const showRules = ref(false);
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
