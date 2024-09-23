<template>
  <div v-show="show" class="wrap flex justify-center items-center">
    <div class="inner flex flex-col justify-between">
      <a-card>
        <div class="flex justify-between items-center">
          <div class="flex justify-between items-center gap-x-12">
            <div class="text-nowrap">{{ t('模板名称') }}</div>
            <a-input v-model:value="stageConfig.name" :placeholder="t('请输入模板名称')"></a-input>
          </div>
          <div>
            <a-button type="primary" @click="confirm">{{ t('确定') }}</a-button>
          </div>
        </div>
      </a-card>

      <div class="flex-1 flex gap-x-8">
        <div class="sidebar w-[300px]">
          <a-card :title="t('价签颜色')" :bordered="false">
            <a-list :bordered="false">
              <a-list-item
                v-for="(item, key) in deviceColorList"
                :key="key"
                :class="{ 'list-item-active': item.value === stageConfig.deviceColor }"
                @click="selectColor(item.value)"
              >
                {{ t(item.label) }}
              </a-list-item>
            </a-list>
          </a-card>

          <Flip @change="onChange"></Flip>

          <a-card :bordered="false" :title="t('分屏')">
            <div class="flex gap-8">
              <a-card
                :body-style="{ padding: '1rem' }"
                v-for="item in directions"
                :key="item.direction"
                :class="{ 'selected-screen': item.direction === stageConfig.split }"
                @click="selectDirection(item)"
              >
                <img :src="item.image" class="w-full h-full" />
              </a-card>
            </div>
          </a-card>

          <a-card v-admin :body-style="{ padding: '12px' }" class="mt-4">
            <div class="flex justify-between items-center">
              <div>LCD</div>
              <a-checkbox v-model:checked="stageConfig.lcd"></a-checkbox>
            </div>
          </a-card>
        </div>
        <div class="device-size flex-1">
          <a-card :title="t('价签尺寸')" :bordered="false" :body-style="{ padding: '12px' }">
            <ul class="grid grid-cols-4 gap-4">
              <li
                v-for="(item, key) in resolutionList"
                :key="key"
                :class="{
                  active: stageConfig.resolutionId === item.resolutionId,
                }"
                class="flex justify-center items-center flex-col relative"
                @click="selectResolution(item.resolutionId)"
              >
                <div class="shape" :style="shapeStyle(item)"></div>
                <div class="absolute">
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
import Flip from './Flip.vue';
import { DICT_ENUM } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';
import type { CSSProperties } from 'vue';
import {
  stageConfig,
  currentStage,
  propMode,
  setStageSize,
  setPerfectScale,
} from '../../data/stage';
import { resolutionList } from '../init';
import { type IDirection, splitScreen, directions } from './create-template';
import type { IResolution } from '@/api/modules/data/resolution';

const deviceColorList = ref();
const { t } = useI18n();
const emit = defineEmits(['update:show']);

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
    width: `${40}px`,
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
  emit('update:show', !props.show);
  const res = resolutionList.value.find(e => {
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
@import './style.scss';
:deep(.arco-card-body) {
  padding: 0;
}
</style>
