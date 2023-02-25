<template>
  <div class="drag-parent relative w-100 h-100">
    <DynoItem
      v-for="item in shapeList"
      :w="item.w"
      :h="item.h"
      :scale="stageConfig.scale"
      :x="item.x"
      :y="item.y"
      :parent="item.parent"
      :id="item.id"
      :z="item.z"
      :axis="item.axis"
      :minHeight="item.minHeight"
      :minWidth="item.minHeight"
      :disableUserSelect="item.disableUserSelect"
      :active="selectSet.has(item.id)"
      :preventDeactivation="item.preventDeactivation"
      :lockAspectRatio="item.lockAspectRatio"
      :grid="item.grid"
      :class="['drag-item',filterBoolean(item.hasBorder,'','no-border')]"
      classNameActive="drag-active"
      @activated="activated(item)"
      @mouseup="mouseup"
      @dragging="dragging"
      @resizing="onResize"
      @mousedown="mousedown"
      v-show="item.show"
      :data-id="item.id"
      :draggable="
        item.draggable && !stageConfig.draggable && !item.lock && !item.edit
      "
      :key="item.id"
      :resizable="item.resizable && !item.lock"
    >
      <!-- 矩形 -->
      <div
        v-if="item.type === 'rect'"
        data-shape
        :style="{ backgroundColor: item.backgroundColor }"
      ></div>
      <!-- 文字 -->
      <div
        v-if="item.type === 'text'"
        :style="getTextStyle(item)"
        data-shape="text"
        class="flex"
        :class="[item.textPosition]"
        :contenteditable="item.edit"
        @blur="onTextBlur(item.id)"
        @focus="onTextFocus(item.id)"
        @dblclick="item.edit = true"
        @keydown="onTextKeyDown(item.id)"
        tabindex="0"
      >{{ item.text }}</div>
      <!-- SVG -->
      <div v-if="item.type === 'svg'" data-shape="svg" :style="svgStyle(item)">
        <img :src="item.src" :width="item.w" :height="item.h" />
      </div>
      <!-- canvas -->
      <div v-if="item.type === 'canvas'" data-shape="canvas">
        <canvas :width="item.w" :height="item.h"></canvas>
      </div>
    </DynoItem>
    <!-- position -->
    <PositionInfo v-show="stageConfig.showSize && currentShape.id && !dragBoxConfig.show" />
    <!-- subline -->
    <SublineVue v-show="stageConfig.showSubline && currentShape.id && !dragBoxConfig.show" />
    <CanvasPanel v-if="showCanvasPanel" />
  </div>
</template>

<script setup lang="ts">
import { DynoItem } from "@/components/drag-vue/index";
import { svgStyle } from "./shape-config/svg.event";
import CanvasPanel from "./panel/CanvasPanel.vue";

import {
  getTextStyle,
  onTextBlur,
  onTextFocus,
  onTextKeyDown,
} from "./shape-config/text.events";
import {
  setComponentMode,
  setHandleScale,
  stageConfig,
} from "@/store/static/stage";
import PositionInfo from "./PositionInfo.vue";
import { dragBoxConfig } from "@/store/static/shapes";
import {
  addIdInSet,
  currentShape,
  selectSet,
  shapeList,
} from "@/store/static/shapes";
import { IShapeProps } from "@/interface/shape/IShape";
import { updateShape } from "@/store/events/shape.actions";
import SublineVue from "./SublineVue.vue";
import { TextType } from "@/store/static/shape.config";
import { filterBoolean } from "@/utils/utils";
import { computed, nextTick } from "vue";
import { showCanvasPanel } from "./panel/bus";
/**
 * todo: 激活触发
 *
 * */
const activated = (item: IShapeProps) => {
  currentShape.value = item;
  var currentDom = document.getElementById(item.id);
  if (!currentDom) return;
  addIdInSet(item);
  /* 设置成组件模式 */
  setComponentMode();
};
/**
 * todo: 拖拽触发
 *
 * */
const dragging = (x: number, y: number) => {
  currentShape.value.x = x;
  currentShape.value.y = y;
};
/**
 * todo: 鼠标抬起触发
 *
 * */
const mouseup = () => {
  currentShape.value.resizable = true;
  nextTick(() => {
    setHandleScale();
  });

  updateShape(currentShape.value);
};
function mousedown() {
  currentShape.value.resizable = false;
}
/**
 * todo: 调整大小触发
 *
 * */
const onResize = (left: number, top: number, width: number, height: number) => {
  currentShape.value.x = left;
  currentShape.value.y = top;
  currentShape.value.w = width;
  /* 这里可能存在问题 */
  currentShape.value.h = height;
};
</script>
<script lang="ts">
export default {
  components: {
    DynoItem,
    SublineVue,
  },
};
</script>
<style lang="scss" scoped></style>
