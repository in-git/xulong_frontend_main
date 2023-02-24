<template>
  <div>
    <!-- 对画布的配置 -->
    <x-collapse expand title="画布配置" class="px-4">
      <x-list-item>
        <x-number-input
          title="宽"
          :disabled="!stageConfig.customSize"
          @onChange="changeWidth"
          :value="w"
        ></x-number-input>
        <x-number-input
          title="高"
          v-model:value="stageConfig.h"
          :disabled="!stageConfig.customSize"
        ></x-number-input>
        <x-checkbox
          title="自定义"
          v-tooltip.top="'使用自定义属性将无法预览'"
          v-model:value="stageConfig.customSize"
        ></x-checkbox>
      </x-list-item>

      <x-list-item class="flex">
        <div class="px-2">
          <span class="text-12 text-999">背景颜色:</span>
          <x-dropdown
            :list="colorList"
            v-model:value="stageConfig.backgroundColor"
          ></x-dropdown>
        </div>
      </x-list-item>
    </x-collapse>

    <x-collapse  title="辅助功能配置" class="px-4">
      <x-list-item>
        <!-- 是否显示标尺 -->
        <x-checkbox
          title="标尺"
          v-model:value="stageConfig.showRule"
        ></x-checkbox>
        <!-- 显示宽度信息 -->
        <x-checkbox
          title="宽度"
          v-model:value="stageConfig.showSize"
        ></x-checkbox>
        <!-- 显示坐标信息 -->
        <x-checkbox
          title="辅助线"
          v-model:value="stageConfig.showSubline"
        ></x-checkbox>
        <!-- 镂空手柄 -->
        <x-checkbox
          title="镂空手柄"
          v-model:value="stageConfig.ghostHandle"
        ></x-checkbox>
      </x-list-item>
    </x-collapse>

    <x-collapse title="硬件配置" class="px-4">
      <div class="px-2">
        <span class="text-12 text-999">设备颜色:</span>
        <x-dropdown
          :list="deviceColorList"
          v-model:value="stageConfig.deviceColor"
        ></x-dropdown>
      </div>
      <x-list-item>
        <!-- 选择尺寸 -->
        <div class="px-2">
          <span class="text-12 text-999">系统尺寸:</span>
          <x-dropdown :list="list" v-model:value="size"></x-dropdown>
        </div>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { setGhostHandle, stageConfig } from "@/store/static/stage";
import { colorList, deviceColorList } from "@/store/static/selection";
import { onMounted, ref, watch } from "vue";
const size = ref(0);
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

/**
 * todo: watch属性
 *
 * */

watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});
</script>

<style lang="scss" scoped></style>
