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
      :classNameHandle="item.lock ? 'hidden-handle' : 'handle'"
    >
      <div
        v-show="item.type === 'rect'"
        data-shape
        :style="{ backgroundColor: item.backgroundColor }"
      ></div>
      <!-- position -->
      <div class="shpae-position" v-show="item.id == currentShape.id">
        <div class="shape-width fixed">w:{{ item.w }}</div>
        <div class="shape-height fixed">h:{{ item.h }}</div>
      </div>
    </DynoItem>
  </div>
</template>

<script setup lang="ts">
import { DynoItem } from "dyno-item";
import "./drag.scss";
import { stageConfig } from "@/store/stage";
import { addIdInSet, currentShape, selectSet, shapeList } from "@/store/shapes";
import { IShapeProps } from "@/interface/shape/IShape";
import { updateShape } from "@/store/events/shape.actions";
import { computed } from "vue";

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
  },
};
</script>
<style lang="scss" scoped>
.shpae-position {
  position: absolute;
  left: 0;
  width: 100%;
  pointer-events: none;
  .shape-width {
    top: 100%;
    text-align: center;
    color: #999;
    width: 60px;
    transform: translateX(-30px);
    left: 50%;
    zoom: 0.5;
  }
  .shape-height {
    left: calc(100% + 2px);
    text-align: center;
    color: #999;
    writing-mode: vertical-rl;
    top: 0;
    height: 100%;
    zoom: 0.5;
  }
}
</style>
