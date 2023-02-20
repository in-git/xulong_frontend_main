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
      :draggable="item.draggable"
      :resizable="item.resizable"
      :minWidth="item.minWidth"
      :lockAspectRatio="item.lockAspectRatio"
      className="drag-item"
      classNameActive="drag-active"
      @activated="activated(item)"
    >
      <div v-show="item.type === 'rect'"></div>
    </DynoItem>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { DynoItem } from "dyno-item";
import "./drag.scss";
import { stageConfig } from "@/store/stage";
import { addIdInSet, selectSet, shapeList } from "@/store/shapes";
import { IShapeProps } from "@/interface/IShape";

/**
 * todo: 激活触发
 *
 * */
const activated = (item: IShapeProps) => {
  addIdInSet(item)
};
</script>
<script lang="ts">
export default {
  components: {
    DynoItem,
  },
};
</script>
<style></style>
