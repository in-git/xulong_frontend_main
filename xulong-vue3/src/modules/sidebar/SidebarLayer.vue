<template>
  <div class="sidebar-layers">
    <ul>
      <li
        v-for="item in layerList"
        class="flex justify-between px-4 cursor-pointer"
        :class="{ active: active.has(item.id) }"
        @click="selectItem(item)"
        @mouseenter="item.showIcon = true"
        @mouseleave="item.showIcon = false"
      >
        <div>
          <x-icon :name="item.icon" ></x-icon>
          {{ item.type }}
        </div>
        <div v-show="item.showIcon">
          <x-icon name="eye" title="显示图层"></x-icon>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { IShapeProps } from "@/interface/IShape";
import { ref } from "vue";

/* 从外部引入  */
const active = ref(new Set());

type _ShapeItem =
  | IShapeProps
  | {
      [key: string]: any;
    };
const layerList = ref<_ShapeItem>([
  {
    type: "rect",
    showIcon: false,
    icon: "square",
    id: 123,
  },
]);
/**
 * todo: 选择图层时触发，点击需要激活对应的组件
 *
 * */
const selectItem = (item: IShapeProps) => {
  active.value.clear();
  active.value.add(item.id);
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
