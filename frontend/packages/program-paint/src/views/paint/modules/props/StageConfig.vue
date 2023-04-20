<template>
  <div>
    <!-- 对画布的配置 -->
    <x-collapse expand title="画布配置" class="px-16">
      <a-space fill direction="vertical" class="mt-8" size="medium">
        <div>
          <a-space size="medium" :fill="true">
            <a-input-number
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.w"
            >
              <template #prefix>
                <span class="text-999 text-12">宽</span>
              </template>
            </a-input-number>
            <a-input-number
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.h"
            >
              <template #prefix>
                <span class="text-999 text-12">高</span>
              </template>
            </a-input-number>
          </a-space>
        </div>
        <div>
          <a-checkbox v-model="stageConfig.customSize">
            <span class="text-12 text-999">自定义</span>
          </a-checkbox>
        </div>
      </a-space>
      <a-divider class="my-12" />
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">背景颜色</div>
        <a-select
          v-model="stageConfig.backgroundColor"
          size="mini"
          :options="colorList"
          style="width: 120px"
          :field-names="{ label: 'title' }"
        >
        </a-select>
      </a-space>

      <a-space class="mt-8" size="medium">
        <a-button shape="circle" size="mini" @click="setPerfectScale">
          <icon-paste />
        </a-button>
        <a-button shape="circle" size="mini" @click="stageConfig.scale = 1">
          <icon-original-size />
        </a-button>
        <a-button shape="circle" size="mini" @click="setChildCenter">
          <icon-refresh />
        </a-button>
      </a-space>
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
      <div>
        <x-dropdown
          title="设备颜色"
          :list="deviceColorList"
          v-model:value="stageConfig.deviceColor"
        ></x-dropdown>
      </div>
      <!-- 选择尺寸 -->
      <div>
        <x-dropdown
          title="设备选择"
          :list="resolutionlist"
          @onChange="setDeviceStage"
          v-if="resolutionlist.length > 0"
          v-model:value="stageConfig.templateResolution"
        ></x-dropdown>
      </div>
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
