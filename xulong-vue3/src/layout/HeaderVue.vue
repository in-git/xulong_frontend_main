<template>
  <div class="layout-header">
    <div class="flex justify-between align-center">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-1 x-button px-3">
          <x-icon name="house"></x-icon>
          <span>返回</span>
        </div>
        <ul class="flex gc-1 x-button">
          <li
            v-for="item in shapeList"
            :key="item.title"
            @click="selectShape(item)"
            class="relative"
            :class="{ active: item.type == currentType }"
            :title="item.title"
          >
            <x-icon color="white" size="18px" name="square"></x-icon>
          </li>
        </ul>
      </div>

      <div class="flex-1 flex justify-between">
        <div>
          <x-icon name="pen" class="mr-1" size="14px"></x-icon>
          <span>中间模板标题</span>
        </div>
        <div>右侧工具栏</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import {  ShapeTypeEnum } from "../interface/IShape";
type shapeType = {
  title: string;
  type: ShapeTypeEnum;
  icon: string;
};
const currentType = ref();
const shapeList = ref<Array<shapeType>>([
  {
    title: "矩形",
    type: ShapeTypeEnum.rect,
    icon: "rect",
  },
]);

/**
 * todo: 选择矩形，圆形等
 *
 * */
const selectShape = (item: shapeType) => {
  currentType.value = item.type;
};
</script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  padding: 0 var(--module-gap-normal);
  background-color: #333;
  color: white;
  ul {
    li {
      width: 48px;
      height: 48px;
      text-align: center;
    }
    li.active {
      background-color: var(--primary);
    }
  }
}
</style>
