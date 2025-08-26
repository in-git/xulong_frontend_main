<template>
  <div v-show="show" class="wrap flex justify-center items-center">
    <div class="inner flex flex-col justify-between">
      <a-card :body-style="{ padding: '12px' }">
        <div class="flex justify-between items-center">
          <div class="flex gap-2">
            <div class="flex justify-between items-center gap-3">
              <div class="text-nowrap">{{ t["模板名称"] }}</div>
              <a-input v-model="stageConfig.name" :placeholder="t['请输入模板名称']"></a-input>
            </div>
          </div>
          <div>
            <a-button type="primary" @click="confirm">{{ t["确定"] }}</a-button>
          </div>
        </div>
      </a-card>

      <div class="flex-1 flex gap-2">
        <div class="sidebar bg-white">
          <li
            class="flex justify-between items-center my-2 p-2"
            @click="setLcd"
            :class="{
              'list-item-active': stageConfig.lcd
            }"
          >
            <div>LCD</div>
          </li>
          <ul>
            <div class="mb-2 p-2">
              {{ t["价签颜色"] }}
            </div>
            <li
              class="my-2 p-2"
              v-for="(item, key) in deviceColorList"
              :key="key"
              :class="{ 'list-item-active': item.value === stageConfig.deviceColor }"
              @click="selectColor(item.value)"
            >
              {{ t[item.label] }}
            </li>
          </ul>
          <!-- <a-card :title="t['价签颜色']" :bordered="false">
            <a-list :bordered="false">
              <a-list-item>
                <div class="flex justify-between items-center">
                  <div>LCD</div>
                  <a-checkbox v-model="stageConfig.lcd"></a-checkbox>
                </div>
              </a-list-item>
              <a-list-item
                v-for="(item, key) in deviceColorList"
                :key="key"
                :class="{ 'list-item-active': item.value === stageConfig.deviceColor }"
                @click="selectColor(item.value)"
              >
                {{ t[item.label] }}
              </a-list-item>
            </a-list>
          </a-card> -->
          <a-card :title="t['翻转']" class="my-2">
            <div class="p-2">
              <Flip @change="onChange" v-model="stageConfig.rotate"></Flip>
            </div>
          </a-card>

          <a-card :bordered="false" :title="t['分屏']">
            <div class="flex p-3 gap-2">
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
        </div>
        <div class="device-size flex-1">
          <a-card :title="t['价签尺寸']" :bordered="false" :body-style="{ padding: '12px' }">
            <ul class="flex">
              <li
                v-for="(item, key) in resolutionList"
                :key="key"
                :class="{
                  active: id == `${item.id}`
                }"
                class="flex justify-center items-center flex-col relative"
                @click="selectResolution(item)"
              >
                <div class="shape" :style="shapeStyle(item)"></div>
                <div class="absolute b-0 l-0 px-3">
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
import {
  currentStage,
  propMode,
  setPerfectScale,
  setStageSize,
  stageConfig
} from "@/views/paint/modules/data/stage";
import { CSSProperties } from "vue";

import { getDictList } from "@/api/service/dict/utils";
import { ResolutionModal } from "@/api/service/model/model";
import { DICT_ENUM } from "@/enum/dict.enum";
import { loadResolution, resolutionList } from "@/views/paint/layout/init";
import Flip from "../../components/Flip.vue";
import { IDirection, directions, splitScreen } from "./create-template";

const deviceColorList = ref();

const t = translate("模板模块");
let id = ref();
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
const selectResolution = (item: ResolutionModal) => {
  currentStage.value.components = [];
  propMode.value = true;
  id.value = item.id;
  stageConfig.value.resolutionId = item.resolutionId;
};

const shapeStyle = (item: ResolutionModal): CSSProperties => {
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
  stageConfig.value.rotate = item.rotate;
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
// const comList = computed(() => {
//   return resolutionList.value.filter((v) => {
//     if (stageConfig.value.lcd) {
//       return (v.id || 0) > 100;
//     }
//     return v;
//   });
// });

const setLcd = async () => {
  stageConfig.value.lcd = !stageConfig.value.lcd;
  await loadResolution(stageConfig.value.lcd);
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
