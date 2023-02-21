<template>
  <div class="drag-parent relative w-100 h-100">
    <DynoItem
      :w="item.w"
      :h="item.h"
      :scale="stageConfig.scale"
      v-for="item in shapeList"
      :x="item.x"
      :y="item.y"
      :parent="item.parent"
      :id="item.id"
      :z="item.z"
      :disableUserSelect="item.disableUserSelect"
      :active="selectSet.has(item.id)"
      :preventDeactivation="item.preventDeactivation"
      :draggable="item.draggable&&!stageConfig.draggable"
      :resizable="item.resizable"
      :minWidth="item.minWidth"
      :lockAspectRatio="item.lockAspectRatio"
      className="drag-item"
      classNameActive="drag-active"
      @activated="activated(item)"
    >
      <div v-show="item.type === 'rect'" data-shape :style="{backgroundColor:item.backgroundColor}"></div>
      <!-- position -->
      <div class="shpae-position " v-show="item.id == currentShape.id" >
        <div class="shape-width fixed">
          w:{{ item.w }}
        </div>
      </div>
    </DynoItem>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { DynoItem } from "dyno-item";
import "./drag.scss";
import { stageConfig } from "@/store/stage";
import { addIdInSet, currentShape, selectSet, shapeList } from "@/store/shapes";
import { IShapeProps } from "@/interface/IShape";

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
  .shape-width {
    top: 100%;
    text-align: center;
    color: #999;
    transform: scale(0.6) translateX(-50%);
    left: 50%;
  }
}
</style>
