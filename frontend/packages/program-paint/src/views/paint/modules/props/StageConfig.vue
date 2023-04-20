<template>
  <div>
    <!-- 对画布的配置 -->
    <x-collapse expand title="画布配置" class="px-16">
      <x-list-item>
        <x-number-input
          title="宽"
          :disabled="!stageConfig.customSize"
          @onChange="changeWidth"
          v-model:value="stageConfig.w"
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

      <x-dropdown
        title="背景颜色"
        :list="colorList"
        class="px-16"
        v-model:value="stageConfig.backgroundColor"
      ></x-dropdown>

      <x-list-item class="px-16">
        <x-icon
          @click="setPerfectScale"
          name="aspect-ratio"
          pointer
          v-tooltip.top="'尺寸自动适应'"
        ></x-icon>
        <x-icon
          @click="stageConfig.scale = 1"
          name="bounding-box-circles"
          pointer
          v-tooltip.top="'原比例'"
        ></x-icon>
        <x-icon
          @click="setChildCenter"
          name="geo-alt"
          pointer
          v-tooltip.top="'画布位置还原'"
        ></x-icon>
      </x-list-item>
    </x-collapse>

    <x-collapse title="辅助功能配置" expand class="px-16">
      <x-list-item class="flex justify-between">
        <!-- 是否显示标尺 -->
        <a-checkbox v-model="stageConfig.showRule">
          <span class="text-12 text-999">标尺</span>
        </a-checkbox>
        <!-- 显示坐标信息 -->
        <a-checkbox v-model="stageConfig.showSubline">
          <span class="text-12 text-999">辅助线</span>
        </a-checkbox>
        <!-- 镂空手柄 -->
        <a-checkbox v-model="stageConfig.ghostHandle"
          ><span class="text-12 text-999">镂空手柄</span>
        </a-checkbox>
      </x-list-item>
    </x-collapse>

    <x-collapse title="硬件配置" expand class="px-16">
      <div class="px-16">
        <x-dropdown
          title="设备颜色"
          :list="deviceColorList"
          v-model:value="stageConfig.deviceColor"
        ></x-dropdown>
      </div>
      <x-list-item>
        <!-- 选择尺寸 -->
        <div class="px-16">
          <x-dropdown
            title="设备选择"
            :list="resolutionlist"
            @onChange="setDeviceStage"
            v-if="resolutionlist.length > 0"
            v-model:value="stageConfig.templateResolution"
          ></x-dropdown>
        </div>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import {
  setChildCenter,
  setGhostHandle,
  setPerfectScale,
  setStageSize,
  stageConfig,
} from "@/data/bus/stage";
import { colorList, deviceColorList } from "@/data/system/selection";
import { resolutionlist } from "@/views/paint/layout/init";
import { watch } from "vue";

/* 对输入的宽度进行校验 */
const changeWidth = (value: number) => {
  if (value <= 100 || value > 1500) {
    return;
  }
  stageConfig.value.w = value;
};
function setDeviceStage(item: any, index: number) {
  var { width, height, scale } = resolutionlist.value[index];
  setStageSize(width, height, Number(scale));
}
/**
 * todo: watch属性
 *
 * */
watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});
</script>

<style lang="scss" scoped></style>
