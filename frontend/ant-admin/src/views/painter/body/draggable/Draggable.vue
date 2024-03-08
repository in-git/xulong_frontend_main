<template>
  <div>
    <VueDraggable
      v-for="item in screenList"
      @activated="onStageActivated(item)"
      :id="[`${item.id}`]"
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
        :data-selection="v.id"
        v-for="(v, k) in item.components"
        v-model:w="v.w"
        v-model:h="v.h"
        v-model:x="v.x"
        v-model:y="v.y"
        v-model:z="v.z"
        :minWidth="v.minWidth"
        :minHeight="v.minHeight"
        :parent="`#${item.id}`"
        :scale="stageConfig.scale"
        :handles-type="painterStore.$state.handleType"
        :handles-size="painterStore.$state.handleSize"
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
        :class="['vdr']"
        @deactivated="onComponentDeactivated(v)"
      >
        <div
          class="component-status"
          :class="[{ active: v.id === currentComponent?.id }, v.hasBorder ? 'has-border' : '']"
        ></div>
        <!-- Text -->
        <div
          v-if="v.type === 'text' || v.type === 'd-text'"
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
            :style="getTextStyle(v)"
          ></textarea>
          <div class="w-100 h-100" :class="[v.textPosition]" v-else :style="getTextStyle(v)">
            <span v-html="highlightText(v.text)"></span>
          </div>
        </div>
        <!-- Rect -->
        <div
          v-if="v.type === 'rect'"
          class="w-100 h-100 rect"
          :style="{
            background: v.backgroundColor,
            outlineColor: v.borderColor,
          }"
        ></div>
        <div v-else-if="v.type === 'qrcode'" class="h-100">
          <template v-if="v.src">
            <img :src="v.src" class="w-100 h-100" />
          </template>
          <div class="w-100 h-100 flex flex-s text-16" v-else>
            <LoadingOutlined spin />
          </div>
        </div>
        <div v-else-if="v.type === 'video'" class="h-100">
          <video class="w-100 h-100" v-if="v.src">
            <source :src="v.src" />
          </video>
          <div v-else class="w-100 h-100 text-center">
            <img :src="videoPng" width="32" />
            <div class="text-12 text-999">Dblclick to Select video</div>
          </div>
        </div>
        <div v-else-if="v.type === 'barcode'" class="h-100">
          <template v-if="v.src">
            <img :src="v.src" class="w-100 h-100" />
          </template>
          <div class="w-100 h-100 flex flex-s text-16" v-else>
            <LoadingOutlined spin />
          </div>
        </div>
        <div v-else-if="v.type === 'image'" class="flex flex-s flex-col h-100 text-999">
          <img :src="imagePng" width="20" />
          <div class="text-12 text-nowrap">
            <div class="mt-8">Dblclick</div>
          </div>
        </div>
        <!-- Dynamic components -->
        <div
          v-else-if="v.type === 'd-image'"
          class="flex align-center justify-center h-100 flex-col flex-nowrap overflow-hidden"
        >
          <div class="text-16 text-nowrap">
            <CloudOutlined class="text-999" />
            <SwapRightOutlined class="text-999" />
            <img :src="imagePng" width="16" />
          </div>
          <div class="text-10">Image</div>
        </div>
        <div
          v-else-if="v.type === 'd-barcode'"
          class="flex align-center justify-center h-100 flex-col flex-nowrap overflow-hidden"
        >
          <div class="text-16 text-nowrap">
            <CloudOutlined class="text-999" />
            <SwapRightOutlined class="text-999" />
            <BarcodeOutlined />
          </div>
          <div class="text-10">Barcode</div>
        </div>
        <div
          v-else-if="v.type === 'd-qrcode'"
          class="flex align-center justify-center h-100 flex-col flex-nowrap overflow-hidden"
        >
          <div class="text-16 text-nowrap">
            <CloudOutlined class="text-999" />
            <SwapRightOutlined class="text-999" />
            <QrcodeOutlined />
          </div>
          <div class="text-10">Qrcode</div>
        </div>
      </VueDraggable>
      <GroupVue :data="groupConfig" />
      <!--  -->
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import { usePainterStore } from '@/store/painter/painter';
import {
  BarcodeOutlined,
  CloudOutlined,
  QrcodeOutlined,
  SwapRightOutlined,
} from '@ant-design/icons-vue';
import VueDraggable from 'draggable-resizable-vue3';
import imagePng from '../../assets/image.png';
import videoPng from '../../assets/video.png';
import { currentComponent, currentStage, screenList } from '../../data/components';
import { addToHistory } from '../../data/redo';
import { stageConfig } from '../../data/stage';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import { painterConfig } from '../data';
import GroupVue from '../group/Group.vue';
import { editText, getTextStyle } from './data';

import { groupConfig } from '../group/data';
const dragging = (x: number, y: number) => {
  // currentComponent.value!.x = x;
  // currentComponent.value!.y = y;
};
function highlightText(input: string): string {
  const pattern = /{{([^{}]*)}}/g;
  return input.replace(pattern, '<span style="color:var(--blue)">$1</span>');
}
const painterStore = usePainterStore();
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
@import './style';
</style>
