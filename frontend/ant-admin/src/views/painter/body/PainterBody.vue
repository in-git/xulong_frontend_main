<template>
  <div class="flex-1 painter-body">
    <ToolbarVue></ToolbarVue>
    <div @wheel="onWheel" class="w-100 h-100 draggable-container" @mousedown="dragPainter">
      <div class="h-100" :style="containerStyle" ref="containerRef">
        <VueDraggable
          :key="stageConfig.id"
          v-model:w="stageConfig.w"
          v-model:h="stageConfig.h"
          v-model:x="stageConfig.x"
          v-model:y="stageConfig.y"
          parent=".draggable-container"
          :scale="painterConfig.scale"
          :resizable="false"
          :draggable="false"
        >
          Container{{ painterConfig.scale }}
        </VueDraggable>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import type { CSSProperties } from 'vue';
import { stageConfig } from '../data/stage';
import { dragPainter, painterConfig, toCenter } from './data';
import ToolbarVue from './toolbar/Toolbar.vue';

const containerRef = ref();

onMounted(() => {
  nextTick(() => {
    toCenter(containerRef);
  });
});

const toFixed = (num: number, scale = 0.02) => {
  return Number((num + scale).toFixed(2));
};
const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    painterConfig.value.scale = toFixed(painterConfig.value.scale, 0.02);
  } else {
    painterConfig.value.scale = toFixed(painterConfig.value.scale, -0.02);
    if (painterConfig.value.scale <= 1) {
      painterConfig.value.scale = 1;
    }
  }
};

const containerStyle = computed((): CSSProperties => {
  return {
    transform: `scale(${painterConfig.value.scale})`,
  };
});
</script>

<style lang="scss" scoped>
.draggable-container {
  border: 1px solid #ddd;
  overflow: hidden;
}
.drv-resizable {
  border: 1px solid #ddd;
}
</style>
