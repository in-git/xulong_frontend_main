<template>
  <div class="flex-1 painter-body relative" id="painter-parent">
    <Ruler />
    <ToolbarVue @to-center="center"></ToolbarVue>
    <div @wheel="onWheel" class="draggable-container" @mousedown="movePainter">
      <div
        class="parent"
        @mousedown.self="panel = 'stage'"
        :style="containerStyle"
        data-selection-area
        ref="containerRef"
      >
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
          class="no-border"
          :class="{ 'parent-disabled': allowDrag }"
        >
          <div class="resolution">{{ stageConfig.w }} x{{ stageConfig.h }}</div>
          <DraggableVue />
        </VueDraggable>
      </div>
    </div>
    <Selection :disable="groupConfig.allowSelection" @end="selectedEnd" @start="start" />
  </div>
</template>

<script setup lang="ts">
import Selection from '@/components/selection/Selection.vue';
import VueDraggable from 'draggable-resizable-vue3';
import { nanoid } from 'nanoid';
import type { CSSProperties } from 'vue';
import { currentComponent, currentStage } from '../data/components';
import { stageConfig } from '../data/stage';
import { panel } from '../right-sidebar/data';
import { allowDrag, movePainter, toCenter } from './data';
import DraggableVue from './draggable/Draggable.vue';
import { groupConfig, removeChildrenFromGroup } from './group/data';
import Ruler from './ruler/Ruler.vue';
import ToolbarVue from './toolbar/Toolbar.vue';
const containerRef = ref();

onMounted(() => {
  center();
});
const center = () => {
  toCenter(containerRef);
};
const toFixed = (num: number, scale = 0.02) => {
  return Number((num + scale).toFixed(2));
};
const start = () => {
  removeChildrenFromGroup();
};
const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    stageConfig.value.scale = toFixed(stageConfig.value.scale, 0.02);
  } else {
    stageConfig.value.scale = toFixed(stageConfig.value.scale, -0.02);
    if (stageConfig.value.scale <= 0.6) {
      stageConfig.value.scale = 0.6;
    }
  }
};

const selectedEnd = (data: string[]) => {
  if (data.length === 0) return;
  if (currentStage.value.components) {
    currentStage.value.components = currentStage.value.components.filter(component => {
      if (data.includes(component.id)) {
        groupConfig.value.selectedComponents.push({
          ...component,
          draggable: false,
          resizable: false,
        });
        return false;
      }
      return component;
    });
  }
  // currentComponent.value = undefined;

  const xArr = groupConfig.value.selectedComponents.reduce<number[]>((acc, element) => {
    acc.push(element.x);
    return acc;
  }, []);
  const maxRight = groupConfig.value.selectedComponents.reduce<number[]>((arr, item) => {
    arr.push(item.x + item.w);
    return arr;
  }, []);
  const maxTop = groupConfig.value.selectedComponents.reduce<number[]>((arr, item) => {
    arr.push(item.y + item.h);
    return arr;
  }, []);
  const yArr = groupConfig.value.selectedComponents.reduce<number[]>((acc, element) => {
    acc.push(element.y);
    return acc;
  }, []);

  const left = Math.min(...xArr);

  const top = Math.min(...yArr);
  groupConfig.value.id = nanoid();
  groupConfig.value.x = left;
  groupConfig.value.w = Math.max(...maxRight) - left;
  groupConfig.value.y = top;

  groupConfig.value.h = Math.max(...maxTop) - top;
  groupConfig.value.selectedComponents.forEach(com => {
    com.x -= groupConfig.value.x;
    com.y -= groupConfig.value.y;
  });
  currentComponent.value = undefined;
  panel.value = 'group';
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
