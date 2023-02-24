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
      className="drag-item"
      classNameActive="drag-active"
      @activated="activated(item)"
      @mouseup="mouseup"
      @dragging="dragging"
      @resizing="onResize"
      v-show="item.show"
      :data-id="item.id"
      :draggable="
        item.draggable && !stageConfig.draggable && !item.lock && !item.edit
      "
      :resizable="item.resizable && !item.lock"
    >
      <!-- 矩形 -->
      <div
        v-show="item.type === 'rect'"
        data-shape
        :style="{ backgroundColor: item.backgroundColor }"
      ></div>

      <div
        v-show="item.type === 'text'"
        :style="getTextStyle(item)"
        data-shape="text"
        :contenteditable="item.edit"
        @blur="onTextBlur(item.id)"
        @dblclick="item.edit = true"
        @input="onTextInput(item.id)"
        tabindex="0"
      >
        {{ item.text }}
      </div>
    </DynoItem>
    <!-- position -->
    <PositionInfo
      v-show="stageConfig.showSize && currentShape.id && !dragBoxConfig.show"
    />
    <!-- subline -->
    <SublineVue
      v-show="stageConfig.showSubline && currentShape.id && !dragBoxConfig.show"
    />
  </div>
</template>

<script setup lang="ts">
// @ts-ignore
import { DynoItem } from "dyno-item";
import { onTextBlur, onTextInput } from "./shape-events/text.events";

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

/**
 * todo: 激活触发
 *
 * */
const activated = (item: IShapeProps) => {
  currentShape.value = item;
  var currentDom = document.getElementById(item.id);
  if (!currentDom) return;
  setHandleScale();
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
 * todo: 拖拽触发
 *
 * */
const mouseup = () => {
  updateShape(currentShape.value);
};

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

/**
 * todo: 组件样式
 *
 * */
const getTextStyle = (item: IShapeProps) => {
  return {
    backgroundColor: item.backgroundColor,
    fontSize: item.fontSize + "px",
    color: item.fontColor + "px",
    lineHeight: item.lineHeight + "px",
  };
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
