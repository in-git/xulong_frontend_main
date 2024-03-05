<template>
  <div class="flex-1 painter-body">
    <ToolbarVue @to-center="center"></ToolbarVue>
    <div @wheel="onWheel" class="draggable-container" @mousedown="dragPainter">
      <div class="parent" ref="containerRef" :style="containerStyle">
        <VueDraggable
          :key="stageConfig.id"
          v-model:w="stageConfig.w"
          v-model:h="stageConfig.h"
          v-model:x="stageConfig.x"
          v-model:y="stageConfig.y"
          :scale="stageConfig.scale"
          :resizable="false"
          :draggable="false"
          :style="{ background: stageConfig.backgroundColor }"
          class="border"
        >
          <div class="resolution">
            {{ stageConfig.w }} x
            {{ stageConfig.h }}
          </div>

          <VueDraggable
            v-for="item in screenList"
            @activated="onStageActivated(item)"
            :class="[!item.active ? 'disabled' : 'active', `${item.id}`]"
            :key="item.id"
            v-model:x="item.x"
            v-model:y="item.y"
            v-model:w="item.w"
            v-model:h="item.h"
            :scale="stageConfig.scale"
            :draggable="false"
            handles-border="none"
            class-name-active="stage-active"
            :resizable="false"
            :style="{
              background: item.backgroundColor,
            }"
          >
            <VueDraggable
              v-for="(v, k) in item.components"
              v-model:w="v.w"
              v-model:h="v.h"
              v-model:x="v.x"
              v-model:y="v.y"
              :minWidth="20"
              :minHeight="20"
              :parent="`.${item.id}`"
              :scale="stageConfig.scale"
              handles-type="borders"
              class-name-active="component-active"
              class="component-item"
              @activated="onComponentActivated(v)"
              @resizing="resizing"
              @dragging="dragging"
            >
              <template v-if="v.type === 'text'">{{ v.text }}</template>
            </VueDraggable>
          </VueDraggable>
        </VueDraggable>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import type { CSSProperties } from 'vue';
import { currentComponent, currentStage, screenList } from '../data/components';
import { stageConfig } from '../data/stage';
import type { DraggableProps } from '../types/types';
import { dragPainter, toCenter } from './data';
import ToolbarVue from './toolbar/Toolbar.vue';

const containerRef = ref();

onMounted(() => {
  center();
});
const center = () => {
  nextTick(() => {
    toCenter(containerRef);
  });
};
const toFixed = (num: number, scale = 0.02) => {
  return Number((num + scale).toFixed(2));
};
const dragging = (x: number, y: number) => {
  // currentComponent.value!.x = x;
  // currentComponent.value!.y = y;
};
const resizing = (x: number, y: number, w: number, h: number) => {
  // currentComponent.value!.w = w;
  // currentComponent.value!.h = h;
};
const onStageActivated = (item: DraggableProps) => {
  screenList.value.forEach(e => {
    e.active = false;
  });
  item.active = true;

  currentStage.value = item;
};

const onComponentActivated = (item: DraggableProps) => {
  currentComponent.value = item;
};

const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    stageConfig.value.scale = toFixed(stageConfig.value.scale, 0.02);
  } else {
    stageConfig.value.scale = toFixed(stageConfig.value.scale, -0.02);
    if (stageConfig.value.scale <= 0.8) {
      stageConfig.value.scale = 0.8;
    }
  }
};

const containerStyle = computed((): CSSProperties => {
  return {
    transform: `scale(${stageConfig.value.scale})`,
  };
});
</script>

<style lang="scss" scoped>
@import './style';
</style>
