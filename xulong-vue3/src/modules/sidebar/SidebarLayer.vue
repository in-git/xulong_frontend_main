<template>
  <div class="sidebar-layers">
    <ul>
      <li
        v-for="item in shapeList"
        class="flex justify-between px-4 cursor-pointer"
        :class="{ active: active.has(item.id) }"
        @click="selectItem(item)"
        @mouseenter="mouseenter(item)"
        @mouseleave="item.showIcon = false"
      >
        <div>
          <x-icon :name="item.icon"></x-icon>
          {{ item.type }}
        </div>
        <div v-show="item.showIcon" class="flex gc-2">
          <x-icon name="eye" title="显示图层"></x-icon>
          <x-icon name="trash" title="删除图层"></x-icon>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { IShapeProps } from "@/interface/IShape";
import { shapeList } from "@/store/shapes";
import { ref } from "vue";

/* 从外部引入  */
const active = ref(new Set());

/**
 * todo: 选择图层时触发，点击需要激活对应的组件
 *
 * */
const selectItem = (item: IShapeProps) => {
  active.value.clear();
  active.value.add(item.id);
};

/**
 * todo: 1.鼠标移动进来激活操作
 *       2.高亮当前图形
 *
 * */
const mouseenter = (item: IShapeProps) => {
  item.showIcon = true;
};
</script>

<style lang="scss" scoped>
.sidebar-layers {
  height: calc(100% - 90px);
  overflow-y: auto;
  li {
    line-height: 32px;
    border: 1px solid transparent;
    &:hover {
      border: 1px solid $primary;
    }
  }
  li.active {
    background-color: $secondary;
    border: 1px solid transparent;
  }
}
</style>
