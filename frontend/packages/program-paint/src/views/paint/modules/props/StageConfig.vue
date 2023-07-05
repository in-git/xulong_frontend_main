<template>
  <div>
    <x-collapse :title="t['硬件配置']" expand class="px-16">
      <a-space fill direction="vertical">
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
    </x-collapse>
    <!-- 对画布的配置 -->
    <x-collapse expand :title="t['画布配置']" class="px-16">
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
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["背景颜色"] }}</div>
        <ColorPicker v-model="stageConfig.backgroundColor"></ColorPicker>
        <!-- <a-select
          v-model="stageConfig.backgroundColor"
          size="mini"
          :options="colorList"
          style="width: 120px"
          :field-names="{ label: 'title' }"
        >
        </a-select> -->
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

    <x-collapse :title="t['其他配置']" expand class="px-16">
      <x-list-item class="flex justify-between flex-wrap">
        <!-- 是否显示标尺 -->
        <a-checkbox v-model="stageConfig.showRule">
          <span class="text-12 text-999">{{ t["标尺"] }}</span>
        </a-checkbox>
        <!-- 显示坐标信息 -->
        <a-checkbox v-model="stageConfig.showSubline">
          <span class="text-12 text-999">{{ t["辅助线"] }}</span>
        </a-checkbox>
        <!-- 镂空手柄 -->
        <a-checkbox v-model="stageConfig.ghostHandle">
          <span class="text-12 text-999">{{ t["镂空手柄"] }}</span>
        </a-checkbox>
        <a-checkbox v-model="stageConfig.showOutline">
          <span class="text-12 text-999">dashed</span>
        </a-checkbox>
      </x-list-item>
    </x-collapse>

    <a-modal
      v-model:visible="modal.visiable"
      @ok="clear"
      :title="t['警告']"
      :ok-text="t['确定']"
      :cancel-text="t['取消']"
    >
      {{ t["将会清空画布"] }}
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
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
import { ref, watch } from "vue";
import translate from "@/hook/useTranslate";
import { shapeList } from "@/data/bus/shapes";
import ListHorizontal from "../components/list-horizontal/ListHorizontal.vue";
import ColorPicker from "../components/color-picker/ColorPicker.vue";
const t = translate("模板模块");

const modal = ref({
  visiable: false,
  id: "",
});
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
  clear();
  // modal.value.visiable = true;
  modal.value.id = id;
};
/**
 * todo:
 *
 * */
const clear = () => {
  shapeList.value = [];
  propMode.value = true;
  const res = resolutionlist.value.find((e) => {
    if (e.resolutionId === modal.value.id) {
      return e;
    }
  });
  if (res) {
    var { width, height, scale } = res;
    setStageSize(width, height, Number(scale));
  }
};
</script>
