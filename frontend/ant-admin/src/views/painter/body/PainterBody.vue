<template>
  <div class="flex-1 painter-body">
    <ToolbarVue></ToolbarVue>
    <div @wheel="onWheel" class="w-100 h-100 draggable-container">
      <div class="h-100" :style="containerStyle">
        <VueDraggable
          v-for="item in componentList"
          :key="item.id"
          v-model:w="item.w"
          v-model:h="item.h"
          v-model:x="item.x"
          v-model:y="item.y"
          parent=".draggable-container"
          :scale="scale"
          :resizable="false"
        >
          Lorem ipsum dolor sit amet consectetur adipisicing elit. Ullam nihil voluptatibus modi
          temporibus aliquam at quaerat earum maxime vero, fuga reiciendis. Ab blanditiis possimus
          iusto consectetur suscipit ullam ducimus nihil.
        </VueDraggable>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import type { CSSProperties } from 'vue';
import { componentList } from '../data/components';
import { scale } from './data';
import ToolbarVue from './toolbar/Toolbar.vue';

const containerStyle = computed((): CSSProperties => {
  return {
    transform: `scale(${scale.value})`,
  };
});

const toFixed = (num: number, scale = 0.02) => {
  return Number((num + scale).toFixed(2));
};
const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    scale.value = toFixed(scale.value, 0.02);
  } else {
    scale.value = toFixed(scale.value, -0.02);
    if (scale.value <= 1) {
      scale.value = 1;
    }
  }
  console.log(scale.value);
};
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
