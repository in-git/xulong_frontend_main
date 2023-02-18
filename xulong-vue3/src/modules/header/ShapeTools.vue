<template>
  <div class="header-shape-list">
    <ul class="flex gc-1 x-button">
      <li
        v-for="item in shapeList"
        :key="item.title"
        @click="selectShape(item)"
        class="relative"
        :class="{ active: item.type == comType }"
        :title="item.title"
      >
        <x-icon color="white" size="18px" name="square"></x-icon>

        <div class="tool-tips p-2 text-12">
          {{ item.desc }}
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { ShapeTypeEnum } from "@/interface/IShape";
import { currentShapeType } from "@/store/shapes";
import { computed, ref } from "vue";
type shapeType = {
  title: string;
  type: ShapeTypeEnum;
  icon: string;
  desc: string;
};
const comType = computed(() => {
  return currentShapeType.value;
});
const shapeList = ref<Array<shapeType>>([
  {
    title: "矩形",
    type: ShapeTypeEnum.rect,
    icon: "rect",
    desc: "创建一个普通的矩形",
  },
]);
/**
 * todo: 选择矩形，圆形等
 *
 * */
const selectShape = (item: shapeType) => {
  currentShapeType.value = item.type;
};
</script>

<style lang="scss" scoped>
.header-shape-list {
  ul {
    li {
      width: 48px;
      height: 48px;

      text-align: center;
      position: relative;
      &:hover {
        .tool-tips {
          display: initial !important;
        }
      }
    }
    li.active {
      background-color: var(--primary);
    }
    .tool-tips {
      text-align: left;
      position: absolute;
      top: calc(100% + 10px);
      width: 100px;
      left: 50%;
      border-radius: var(--small-radius);
      color: white;
      background-color: #333;
      z-index: 10;
      line-height: 16px;
      display: none;
      transform: translateX(-50%);
    }
  }
}
</style>
