<template>
  <div>
    <!-- 对画布的配置 -->
    <x-collapse expand :title="t['画布配置']" class="px-16">
      <a-space fill direction="vertical" class="mt-8" size="medium">
        <div>
          <a-space size="medium" :fill="true">
            <a-input-number
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.w"
            >
              <template #prefix>
                <span class="text-999 text-12">{{ t['宽'] }}</span>
              </template>
            </a-input-number>
            <a-input-number
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.h"
            >
              <template #prefix>
                <span class="text-999 text-12">{{ t['高'] }}</span>
              </template>
            </a-input-number>
          </a-space>
        </div>
        <div>
          <a-checkbox v-model="stageConfig.customSize">
            <span class="text-12 text-999">{{ t['自定义'] }}</span>
          </a-checkbox>
        </div>
      </a-space>
      <a-divider class="my-12" />
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t['背景颜色'] }}</div>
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
          <span class="text-12 text-999">{{ t['标尺'] }}</span>
        </a-checkbox>
        <!-- 显示坐标信息 -->
        <a-checkbox v-model="stageConfig.showSubline">
          <span class="text-12 text-999">{{ t['辅助线'] }}</span>
        </a-checkbox>
        <!-- 镂空手柄 -->
        <a-checkbox v-model="stageConfig.ghostHandle"
          ><span class="text-12 text-999">{{ t['镂空手柄'] }}</span>
        </a-checkbox>
      </x-list-item>
    </x-collapse>

    <x-collapse title="硬件配置" expand class="px-16">
      <a-space fill direction="vertical">
        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">{{ t['设备颜色'] }}</div>
          <a-select
            v-model="stageConfig.deviceColor"
            size="mini"
            :options="deviceColorList"
            style="width: 120px"
            :field-names="{ label: 'title' }"
            @change="selectResolution"
          >
          </a-select>
        </a-space>
        <!-- 选择尺寸 -->
        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">{{ t['选择尺寸'] }}</div>
          <a-select
            v-model="stageConfig.templateResolution"
            size="mini"
            :options="resolutionlist"
            style="width: 120px"
            :field-names="{ label: 'title' }"
            @change="selectResolution"
          >
          </a-select>
        </a-space>

        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">{{t['选择屏幕']}}</div>
          <a-select
            v-model="stageConfig.type"
            size="mini"
            :options="deviceType"
            style="width: 120px"
            :field-names="{ label: 'title' }"
            @change="selectResolution"
          >
          </a-select>
        </a-space>
      </a-space>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { deviceType } from '@/data/system/selection';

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
import translate from '@/hook/useTranslate';
const t = translate("模板模块")
/**
 * todo: watch属性
 *
 * */
watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});

/**
 * todo:
 *
 * */
const selectResolution = (id: any) => {
  console.log("change", resolutionlist.value);
  const res = resolutionlist.value.find((e) => {
    if (e.resolutionId === id) {
      return e;
    }
  });
  if (res) {
    var { width, height, scale } = res;
    setStageSize(width, height, Number(scale));
  }
};
</script>

<style lang="scss" scoped></style>
