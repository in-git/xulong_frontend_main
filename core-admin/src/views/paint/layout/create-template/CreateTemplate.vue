<template>
  <div v-show="show" class="wrap flex flex-s">
    <div class="inner flex flex-col justify-between">
      <div class="input">
        <input
          ref="input"
          v-model="stageConfig.name"
          type="text"
          :placeholder="t['请输入模板名称']"
        />
      </div>
      <div class="flex-1 flex gc-8">
        <div class="sidebar">
          <div class="mb-12">{{ t["价签颜色"] }}</div>
          <ul class="flex gr-8 flex-col device-color">
            <li
              v-for="(item, key) in deviceColorList"
              :key="key"
              :class="{ active: item.value === stageConfig.deviceColor }"
              @click="selectColor(item.value)"
            >
              {{ item.label }}
            </li>
          </ul>
          <div class="flex justify-between align-center py-12">
            <div>水平翻转</div>
            <a-checkbox v-model="stageConfig.flipX"></a-checkbox>
          </div>
          <div class="flex justify-between align-center py-12">
            <div>垂直翻转</div>
            <a-checkbox v-model="stageConfig.flipY"></a-checkbox>
          </div>
          <div class="mb-12">{{ t["分屏"] }}</div>
          <ul class="flex w-100 flex-wrap direction">
            <li
              v-for="item in directions"
              :key="item.direction"
              class="p-8 w-45"
              :class="{ active: item.direction === stageConfig.split }"
              @click="selectDirection(item)"
            >
              <img :src="item.image" width="64" />
            </li>
          </ul>
        </div>
        <div class="device-size flex-1">
          <div class="mb-12">{{ t["价签尺寸"] }} 【{{ resolutionList.length }}】</div>
          <ul class="flex">
            <li
              v-for="(item, key) in resolutionList"
              :key="key"
              :class="{
                active: stageConfig.resolutionId === item.resolutionId
              }"
              class="flex flex-s flex-col relative"
              @click="selectResolution(item.resolutionId)"
            >
              <div class="shape" :style="shapeStyle(item)"></div>
              <div class="absolute b-0 l-0 px-12">
                {{ item.description }}
              </div>
            </li>
          </ul>
        </div>
      </div>

      <div class="text-center">
        <div class="confirm" @click="confirm">{{ t["确定"] }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { IResolution } from "@/api/service/resolution/types";
import {
  currentStage,
  propMode,
  setGhostHandle,
  setPerfectScale,
  setStageSize,
  stageConfig
} from "@/data/bus/stage";
import { deviceColorList } from "@/data/system/selection";
import translate from "@/hook/useTranslate";
import { resolutionList } from "@/views/paint/layout/init";
import { CSSProperties, onMounted, ref, watch } from "vue";
import { IDirection, directions, splitScreen } from "./create-template";

const t = translate("模板模块");

const emit = defineEmits(["update:show"]);
watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});
const selectDirection = (item: IDirection) => {
  stageConfig.value.split = item.direction;
};
const input = ref();
const props = defineProps<{
  show: boolean;
}>();

const selectResolution = (id: string) => {
  currentStage.value.components = [];
  propMode.value = true;

  stageConfig.value.resolutionId = id;
};
const shapeStyle = (item: IResolution): CSSProperties => {
  const wRatio = item.width / item.height;
  return {
    height: `${40 / wRatio}px`,
    width: `${40}px`
  };
};
onMounted(() => {
  const inputEl = input.value as HTMLInputElement;
  inputEl.onfocus = () => {
    inputEl.select();
  };
});
const selectColor = (color: any) => {
  stageConfig.value.deviceColor = color;
};

const confirm = () => {
  emit("update:show", !props.show);
  const res = resolutionList.value.find((e) => {
    if (e.resolutionId === stageConfig.value.resolutionId) {
      return e;
    }
    return null;
  });
  // resetStage();
  stageConfig.value.subs = [];
  if (res) {
    const { width, height, scale } = res;
    let w = 0;
    let h = 0;
    if (stageConfig.value.flipX) {
      w = height;
      h = width;
    } else {
      w = width;
      h = height;
    }
    splitScreen(w, h);
    setStageSize(w, h, Number(scale));
    setPerfectScale();
  }
};
</script>

<style lang="scss" scoped>
@import "./style.scss";
</style>
