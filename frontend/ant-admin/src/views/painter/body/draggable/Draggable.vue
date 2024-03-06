<template>
  <div>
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
      style="border: none"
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
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import { currentComponent, currentStage, screenList } from '../../data/components';
import { stageConfig } from '../../data/stage';
import type { DraggableProps } from '../../types/types';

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
</script>

<style lang="scss" scoped>
.active {
  background: white;
  border: 1px solid var(--primary);
}

.stage-active {
  outline: 1px solid var(--pink) !important;
}

.disabled {
  background: #eee;
  border: 1px solid transparent;
}
.component-active {
  border: 1px solid var(--primary) !important;
}
.component-item {
  border: 1px solid #aaa;
}
</style>
