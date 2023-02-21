<template>
  <div
    class="layout-content w-100 relative"
    @mousedown="mousedown"
    ref="parentDom"
    @wheel="wheel"
  >
    <div
      :left="offset.left"
      :top="offset.top"
      :style="style"
      class="canvas relative"
    >
      <div v-show="stageConfig.showRule">
        <HorizontalRule :width="stageConfig.w" />
        <VerticalRule :height="stageConfig.h" />
      </div>
      <DragVue />
    </div>
  </div>
</template>

<script setup lang="ts">
import { stageConfig } from "@/store/stage";
import { range } from "@/utils/utils";
import { computed, onMounted, onUnmounted, ref } from "vue";
import DragVue from "./DragVue.vue";
import HorizontalRule from "./rules/HorizontalRule.vue";
import VerticalRule from "./rules/VerticalRule.vue";

const offset = ref({
  left: 0,
  /* 偏移量 */
  top: 0,
  /* 子组件最大能拖拽到的值 */
  maxWidth: 0,
  /* 偏移原点 */
  ox: 0,
  oy: 0,
});
/**
 * todo: 当键盘按下的时候才能拖拽
 *
 * */

const parentDom = ref();
const keydown = (e: KeyboardEvent) => {
  if (e.key == " ") {
    stageConfig.value.draggable = true;
  }
};
const keyup = (e: KeyboardEvent) => {
  if (e.key == " ") {
    stageConfig.value.draggable = false;
  }
};

/**
 * todo: 滚动放大
 *
 * */
const wheel = (e: WheelEvent) => {
  e.preventDefault();

  if (e.deltaY > 0) {
    stageConfig.value.scale += 0.05;
  } else {
    stageConfig.value.scale -= 0.05;
  }

  offset.value.ox = e.x;
  offset.value.oy = e.y;
};

/* 初始化居中，监听键盘事件 */
onMounted(() => {
  setChildCenter();
  window.addEventListener("keydown", keydown);
  window.addEventListener("keyup", keyup);
});
/* 移除事件 */
onUnmounted(() => {
  window.removeEventListener("keydown", keydown);
  window.removeEventListener("keydown", keyup);
});
/**
 * todo: 设置子元素居中
 *
 * */
const setChildCenter = () => {
  var parent = parentDom.value as HTMLDivElement;
  if (!parent) return;
  var parentRect = parent.getBoundingClientRect();
  offset.value.left = parentRect.width / 2 - stageConfig.value.w / 2;
  offset.value.top = parentRect.height / 2 - stageConfig.value.h / 2;
  offset.value.maxWidth = parentRect.width;
};

/* 鼠标按下 */
const mousedown = (event: MouseEvent) => {
  if (!stageConfig.value.draggable) return;
  let ox = event.x - offset.value.left;
  let oy = event.y - offset.value.top;
  const mousemove = (evt: MouseEvent) => {
    offset.value.top = range(evt.y - oy, 0, innerHeight - stageConfig.value.h);
    offset.value.left = range(
      evt.x - ox,
      0,
      offset.value.maxWidth - stageConfig.value.w
    );
  };
  const mouseup = (evt: MouseEvent) => {
    window.removeEventListener("mouseup", mouseup);
    window.removeEventListener("mousemove", mousemove);
  };
  window.addEventListener("mousemove", mousemove);
  window.addEventListener("mouseup", mouseup);
};

/**
 * todo: 核心样式
 *
 * */
const style = computed(() => {
  return {
    width: stageConfig.value.w + "px",
    height: stageConfig.value.h + "px",
    left: offset.value.left / stageConfig.value.scale + "px",
    top: offset.value.top / stageConfig.value.scale + "px",
    zoom: stageConfig.value.scale,
    // transform: `scale(${stageConfig.value.scale})`,
    backgroundColor: stageConfig.value.backgroundColor,
  };
});
</script>

<style lang="scss" scoped>
.layout-content {
  background-color: #f8f8f8;
  min-width: 750px;
  overflow: hidden;
  width: 100%;
}
.canvas {
  position: absolute;
}
</style>
