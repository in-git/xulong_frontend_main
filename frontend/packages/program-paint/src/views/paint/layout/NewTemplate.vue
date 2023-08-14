<template>
  <div>
    <a-space fill direction="vertical" size="large">
      <a-space class="flex justify-between align-top">
        <div class="text-12 text-999">{{ t["模板名称"] }}</div>
        <a-input
          size="mini"
          v-model="stageConfig.name"
          :placeholder="t['请输入模板名称']"
          :max-length="50"
          show-word-limit
          style="width: 140px;"
        ></a-input>
      </a-space>
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["背景颜色"] }}</div>
        <ColorPicker v-model="stageConfig.backgroundColor"></ColorPicker>
      </a-space>
      <a-space class="flex justify-between align-top" fill>
        <div class="text-12 text-999">{{ t["设备颜色"] }}</div>
        <list-horizontal
          v-model="stageConfig.deviceColor"
          :list="deviceColorList"
        ></list-horizontal>
      </a-space>
      <!-- 选择尺寸 -->
      <a-space class="flex justify-between align-top" fill>
        <div class="text-12 text-999">{{ t["选择尺寸"] }}</div>
        <list-horizontal
          v-model="stageConfig.resolutionId"
          @change="selectResolution"
          :list="resolutionlist"
          model
          class="list-horizontal"
        ></list-horizontal>
        <!-- <a-select
            v-model="stageConfig.resolutionId"
            size="mini"
            :options="resolutionlist"
            style="width: 140px"
            :field-names="{ label: 'title' }"
            @change="selectResolution"
          >
          </a-select> -->
      </a-space>
    </a-space>
    <!-- 对画布的配置 -->
    <!-- <x-collapse expand :title="t['画布配置']" class="px-16">
      <a-space fill direction="vertical" class="mt-8" size="medium">
        <div>
          <a-space size="medium" :fill="true">
            <a-input-number
              style="width: 140px"
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.w"
            >
              <template #prefix>
                <span class="text-999 text-12">{{ t["宽"] }}</span>
              </template>
            </a-input-number>
            <a-input-number
              style="width: 140px"
              :disabled="!stageConfig.customSize"
              size="mini"
              v-model="stageConfig.h"
            >
              <template #prefix>
                <span class="text-999 text-12">{{ t["高"] }}</span>
              </template>
            </a-input-number>
          </a-space>
        </div>
        <div>
          <a-checkbox v-model="stageConfig.customSize">
            <span class="text-12 text-999">{{ t["自定义"] }}</span>
          </a-checkbox>
        </div>
      </a-space>
      <a-divider class="my-12" />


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
    </x-collapse> -->
  </div>
</template>

<script setup lang="ts">
import {
  propMode,
  setChildCenter,
  setGhostHandle,
  setPerfectScale,
  setStageSize,
  stageConfig,
} from "@/data/bus/stage";
import { colorList, deviceColorList } from "@/data/system/selection";
import { resolutionlist } from "@/views/paint/layout/init";
import { watch } from "vue";
import translate from "@/hook/useTranslate";
import { shapeList } from "@/data/bus/shapes";
import ListHorizontal from "@/views/paint/modules/components/list-horizontal/ListHorizontal.vue";
import ColorPicker from "@/views/paint/modules/components/color-picker/ColorPicker.vue";
const t = translate("模板模块");
watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});

const selectResolution = (id: any) => {
  shapeList.value = [];
  propMode.value = true;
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

<style lang="scss" scoped>
.list-horizontal {
  max-height: 200px;
  overflow-y: auto;
  overflow-x: hidden;
}
</style>
