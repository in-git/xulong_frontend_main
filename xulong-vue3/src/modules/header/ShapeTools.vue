<template>
  <div class="header-shape-list">
    <ul class="flex gc-1 x-button">
      <li
        v-for="item in shapeList"
        :key="item.title"
        class="relative"
        :title="item.title"
      >
        <x-icon color="white" size="18px" name="square"></x-icon>
        <x-icon
          name="chevron-compact-down"
          v-show="!!item.children"
          class="ml-1"
          size="12px"
        ></x-icon>

        <div class="sub-list text-12">
          <div
            class="sub-item p-2 flex justify-between align-center"
            v-for="m in item.children"
            @click.stop="selectShape(item)"
          >
            <div>
              {{ m.title }}
            </div>
            <div class="text-white text-12">{{ item.hotkey }}</div>
          </div>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { createRect, currentShapeType } from "@/store/shapes";
import { computed, ref } from "vue";
type shapeType = {
  title: string;
  type: string;
  icon: string;
  desc: string;
  hotkey?: string;
  showSubList: boolean;
  children?: Array<shapeType>;
};
const comType = computed(() => {
  return currentShapeType.value;
});
const shapeList = ref<Array<shapeType>>([
  {
    title: "矩形",
    type: "rect",
    icon: "rect",
    desc: "创建一个普通的矩形",
    showSubList: false,
    hotkey: "CTRL + R",
    children: [
      {
        title: "矩形",
        type: "rect",
        icon: "rect",
        desc: "创建一个普通的矩形",
        showSubList: false,
        hotkey: "CTRL + R",
      },
      {
        title: "圆形",
        type: "circle",
        icon: "circle",
        desc: "创建一个普通的矩形",
        showSubList: false,
        hotkey: "CTRL + W",
      },
    ],
  },
]);
/**
 * todo: 选择矩形，圆形等
 *
 * */
const selectShape = (item: shapeType) => {
  currentShapeType.value = item.type;
  createRect();
};
</script>

<style lang="scss" scoped>
.header-shape-list {
  ul {
    li {
      width: 68px;
      height: 48px;

      text-align: center;
      position: relative;
      &:hover {
        .sub-list {
          display: initial !important;
        }
      }
    }
    li.active {
      background-color: $primary;
    }
    .sub-list {
      text-align: left;
      position: absolute;
      top: calc(100%);
      width: 200px;
      border-radius: 2px;
      color: white;
      background-color: #4d4d4d;
      z-index: 10;
      left: 0;

      display: none;
      overflow: hidden;
      .sub-item {
        overflow: hidden;
        line-height: $line-height;
        &:hover {
          background-color: $primary;
        }
      }
    }
  }
}
</style>
