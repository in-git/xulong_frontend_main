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
      :disableUserSelect="item.disableUserSelect"
      :active="selectSet.has(item.id)"
      :preventDeactivation="item.preventDeactivation"
      :minWidth="item.minWidth"
      :lockAspectRatio="item.lockAspectRatio"
      className="drag-item"
      classNameActive="drag-active"
      @activated="activated(item)"
      @mouseup="mouseup"
      @dragging="dragging"
      @resizing="onResize"
      v-show="item.show"
      :data-id="item.id"
      :draggable="item.draggable && !stageConfig.draggable && !item.lock"
      :resizable="item.resizable && !item.lock"
      :classNameHandle="showHandler ? 'hidden-handle' : 'handle'"
    >
      <div
        v-show="item.type === 'rect'"
        data-shape
        :style="{ backgroundColor: item.backgroundColor }"
      ></div>
    </DynoItem>
    <!-- position -->
    <PositionInfo v-show="stageConfig.showSize&&currentShape.id&&!dragBoxConfig.show"/>
    <!-- subline -->
    <SublineVue v-show="stageConfig.showSubline&&currentShape.id&&!dragBoxConfig.show" />
  </div>
</template>

<script setup lang="ts">
import { DynoItem } from "dyno-item";
import "./drag.scss";
import { stageConfig } from "@/store/stage";
import PositionInfo from "./PositionInfo.vue";
import { dragBoxConfig } from '@/store/shapes';
import {
  addIdInSet,
  currentShape,
  selectSet,
  shapeList,
  showHandler,
} from "@/store/shapes";
import { IShapeProps } from "@/interface/shape/IShape";
import { updateShape } from "@/store/events/shape.actions";
import SublineVue from "./SublineVue.vue";

/**
 * todo: 激活触发
 *
 * */
const activated = (item: IShapeProps) => {
  currentShape.value = item;
  var currentDom = document.getElementById(item.id);
  if (!currentDom) return;
  addIdInSet(item);
};
/**
 * todo: 拖拽触发
 *
 * */
const dragging = (x: number, y: number) => {
  currentShape.value.x = x;
  currentShape.value.y = y;

  /* 吸附 */
  // shapeList.value.forEach((shape) => {
  //   if (shape !== currentShape.value) {
  //     if (Math.abs(shape.x - currentShape.value.x) < 10) {
  //       var dom = document.getElementById(currentShape.value.id) as HTMLElement
  //       dom.style.left=shape.x+'px'
  //     }
  //   }
  // });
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
