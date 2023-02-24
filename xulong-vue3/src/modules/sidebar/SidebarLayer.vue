<template>
  <div class="sidebar-layers">
    <ul>
      <li
        v-for="item in comList"
        class="flex justify-between px-4 cursor-pointer align-center text-nowrap"
        :class="{ active: selectSet.has(item.id) }"
        @mousedown="selectItem(item)"
        @mouseenter="mouseenter(item)"
        @mouseleave="item.showIcon = false"
        :key="item.id"
      >
        <div>
          <x-icon :name="item.icon" class="mr-1"></x-icon>
          {{ item.type }}-{{ item.z }}-{{ item.id.slice(0, 5) }}
        </div>
        <div v-show="item.showIcon" class="flex">
          <x-icon
            name="arrow-bar-up"
            title="上移一层"
            @click="moveUp(item.z)"
            :v-show="getMaxIndex() !== item.z"
          ></x-icon>
          <x-icon
            name="arrow-bar-down"
            title="下移一层"
            @click="moveDown(item.z)"
          ></x-icon>

          <x-icon
            :name="item.show ? 'eye' : 'eye-slash'"
            title="显示/隐藏图层"
            @click="toggleById(item.id)"
          ></x-icon>
          <x-icon
            name="trash"
            title="删除图层"
            @click="deleteShapeById(item.id)"
          ></x-icon>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { IShapeProps } from "@/interface/shape/IShape";
import {
  deleteShapeById,
  getMaxIndex,
  moveDown,
  moveUp,
  toggleById,
} from "@/store/events/shape.actions";
import { addIdInSet, selectSet, shapeList } from "@/store/static/shapes";
import { computed } from "vue";

/* 从外部引入  */

/**
 * todo: 选择图层时触发，点击需要激活对应的组件
 *
 * */
type ShapConfigType = IShapeProps & { [key: string]: any };
const selectItem = (item: ShapConfigType) => {
  addIdInSet(item);
};

/**
 * todo: 1.鼠标移动进来激活操作
 *       2.高亮当前图形
 *
 * */
const mouseenter = (item: ShapConfigType) => {
  item.showIcon = true;
};

const comList = computed(() => {
  return shapeList.value;
});
</script>

<style lang="scss" scoped>
.sidebar-layers {
  ul {
    height: calc(100vh - 72px);
    overflow-y: auto;
  }
  li {
    line-height: 32px;
    border: 1px solid transparent;
    margin-bottom: 1px;
    &:hover {
      border: 1px solid $primary;
    }
  }
  li.active {
    background-color: rgb(229, 244, 255);
    border: 1px solid transparent;
  }
}
</style>
