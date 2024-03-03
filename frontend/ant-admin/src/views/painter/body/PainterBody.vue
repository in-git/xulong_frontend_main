<template>
  <div class="flex-1 painter-body">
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

const scale = ref(1);

const containerStyle = computed((): CSSProperties => {
  return {
    transform: `scale(${scale.value})`,
  };
});

const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    scale.value += 0.02;
  } else {
    scale.value -= 0.02;
    if (scale.value <= 1) {
      scale.value = 1;
    }
  }
};
</script>

<style lang="scss" scoped>
.draggable-container {
  border: 1px solid #ddd;
  overflow: hidden;
}
</style>
