<template>
  <div>
    <VueDraggable
      v-for="item in screenList"
      @activated="onStageActivated(item)"
      :class="[`${item.id}`]"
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
      @click.stop="panel = 'stage'"
      :style="{
        background: item.backgroundColor,
      }"
    >
      <div class="disabled" v-if="!item.active"></div>
      <VueDraggable
        v-for="(v, k) in item.components"
        v-model:w="v.w"
        v-model:h="v.h"
        v-model:x="v.x"
        v-model:y="v.y"
        v-model:z="v.z"
        :minWidth="5"
        :minHeight="5"
        :parent="`.${item.id}`"
        :scale="stageConfig.scale"
        handles-type="borders"
        class-name-active="component-active"
        class="component-item"
        :draggable="v.draggable"
        :resizable="v.resizable"
        @activated="onComponentActivated(v)"
        @resizing="resizing"
        @dragging="dragging"
        @click.stop="panel = 'component'"
        @dragstop="dragstop(v)"
        @resizestop="resizestop(v)"
        :lockAspectRatio="v.lockAspectRatio"
        @deactivated="onComponentDeactivated(v)"
      >
        <!-- Text -->
        <div
          v-if="v.type === 'text'"
          :contenteditable="v.edit"
          @dblclick="editText(v)"
          class="w-100 h-100"
          :id="`component-${v.id}`"
        >
          <textarea
            class="w-100 h-100"
            v-focus
            @blur="blur(v)"
            v-if="v.edit"
            v-model="v.text"
            v-input-select
            :class="[v.textPosition]"
          ></textarea>
          <div class="w-100 h-100" :class="[v.textPosition]" v-else :style="getTextStyle(v)">
            {{ v.text }}
          </div>
        </div>
      </VueDraggable>
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import { currentComponent, currentStage, screenList } from '../../data/components';
import { addToHistory } from '../../data/redo';
import { stageConfig } from '../../data/stage';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import { painterConfig } from '../data';
import { editText, getTextStyle } from './data';

const dragging = (x: number, y: number) => {
  // currentComponent.value!.x = x;
  // currentComponent.value!.y = y;
};
const dragstop = (data: DraggableProps) => {
  addToHistory(`Move ${data.type}`);
};
const resizestop = (data: DraggableProps) => {
  addToHistory(`Resize ${data.type}`);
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
  panel.value = 'stage';
};

const onComponentActivated = (item: DraggableProps) => {
  currentComponent.value = item;
  painterConfig.value.allowDrag = false;
};

const onComponentDeactivated = (config: DraggableProps) => {};
const blur = (config: DraggableProps) => {
  /* For text */
  config.draggable = true;
  config.resizable = true;
  config.edit = false;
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
  background: #e0e0e0a8;
  border: 1px solid transparent;
  position: absolute;
  top: 0;
  width: 100%;
  height: 100%;
  z-index: 10;
  left: 0;
}
.component-active {
  border: 1px solid var(--primary) !important;
}
.component-item {
  border: 1px solid #aaa;
}
textarea {
  resize: none;
  border: none;
  padding: 0;
}
</style>
