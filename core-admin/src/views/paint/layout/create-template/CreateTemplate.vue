<template>
  <div v-show="show" class="wrap flex flex-s">
    <div class="inner flex flex-col justify-between">
      <a-card :body-style="{ padding: '12px' }">
        <div class="flex justify-between align-center">
          <div class="flex justify-between align-center gc-12">
            <div class="text-nowrap">{{ t["模板名称"] }}</div>
            <a-input v-model="stageConfig.name" :placeholder="t['请输入模板名称']"></a-input>
          </div>
          <div>
            <a-button type="primary" @click="confirm">{{ t["确定"] }}</a-button>
          </div>
        </div>
      </a-card>

      <div class="flex-1 flex gc-8">
        <div class="sidebar">
          <a-card :title="t['价签颜色']" :bordered="false">
            <a-list :bordered="false">
              <a-list-item
                v-for="(item, key) in deviceColorList"
                :key="key"
                :class="{ 'list-item-active': item.value === stageConfig.deviceColor }"
                @click="selectColor(item.value)"
              >
                {{ t[item.label] }}
              </a-list-item>
            </a-list>
          </a-card>

          <Flip @change="onChange"></Flip>

          <a-card :bordered="false" :title="t['分屏']">
            <div class="flex p-12 g-8">
              <a-card
                v-for="item in directions"
                :key="item.direction"
                :class="{ 'selected-screen': item.direction === stageConfig.split }"
                @click="selectDirection(item)"
              >
                <img :src="item.image" height="46" />
              </a-card>
            </div>
          </a-card>

          <a-card v-auth :body-style="{ padding: '12px' }" class="mt-4">
            <div class="flex justify-between align-center">
              <div>LCD</div>
              <a-checkbox v-model="stageConfig.lcd"></a-checkbox>
            </div>
            <a-divider></a-divider>
            <div class="flex justify-between align-center">
              <div>是否占位</div>
              <a-switch
                v-model="stageConfig.placeholders"
                :checked-value="'1'"
                :unchecked-value="'0'"
              ></a-switch>
            </div>
          </a-card>
        </div>
        <div class="device-size flex-1">
          <a-card :title="t['价签尺寸']" :bordered="false" :body-style="{ padding: '12px' }">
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
          </a-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { IResolution } from "@/api/service/resolution/types";

import {
  currentStage,
  propMode,
  setPerfectScale,
  setStageSize,
  stageConfig
} from "@/data/bus/stage";
import { ref, onMounted, CSSProperties } from "vue";
import translate from "@/hook/useTranslate";
import { resolutionList } from "@/views/paint/layout/init";
import { getDictList } from "@/api/service/dict/utils";
import { DICT_ENUM } from "@/enum/dict.enum";
import { IDirection, directions, splitScreen } from "./create-template";
import Flip from "./Flip.vue";

const deviceColorList = ref();
const t = translate("模板模块");

const emit = defineEmits(["update:show"]);

const selectDirection = (item: IDirection) => {
  stageConfig.value.split = item.direction;
};
const getDeviceList = async () => {
  deviceColorList.value = await getDictList(DICT_ENUM.DEVICE_COLOR);
};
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

const selectColor = (color: any) => {
  stageConfig.value.deviceColor = color;
};
const onChange = (item: any) => {
  stageConfig.value.flipX = item.flipX;
  stageConfig.value.swap = item.swap;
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
    if (stageConfig.value.swap) {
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

onMounted(() => {
  getDeviceList();
});
</script>

<style lang="scss" scoped>
@import "./style.scss";
:deep(.arco-card-body) {
  padding: 0;
}
</style>
