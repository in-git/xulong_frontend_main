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

      <!-- 框选区域 -->
      <div
        class="selection"
        :style="selectionStyle"
        v-bind="selectionConfig"
        v-show="selectionConfig.show"
      ></div>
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

/* 框选区域 */
const selectionConfig = ref({
  left: 0,
  top: 0,
  width: 0,
  height: 0,
  show: false,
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
  let ox = event.x - offset.value.left;
  let oy = event.y - offset.value.top;
  var target = event.target as HTMLElement;
  /* 如果是点在图形里面就取消框选 */
  var isInTheDragBox = target.closest(".draggable");
  if (!stageConfig.value.draggable && !isInTheDragBox) {
    /* 框选逻辑 */
    selectionConfig.value.show = true;
    selectionConfig.value.left = event.x;
    selectionConfig.value.top = event.y;
  }

  const mousemove = (evt: MouseEvent) => {
    /* 整个画布拖拽的逻辑 */
    if (stageConfig.value.draggable) {
      offset.value.top = range(
        evt.y - oy,
        0,
        innerHeight - stageConfig.value.h
      );
      offset.value.left = range(
        evt.x - ox,
        0,
        offset.value.maxWidth - stageConfig.value.w
      );
    } else {
      /* 框选的逻辑 */
      var offsetX = evt.x - event.x;
      var offsetY = evt.y - event.y;
      if (offsetX > 0) {
        selectionConfig.value.width = evt.x - event.x;
        selectionConfig.value.left = event.x;
      } else {
        selectionConfig.value.left = evt.x;
        selectionConfig.value.width = Math.abs(evt.x - event.x);
      }
      if (offsetY > 0) {
        /* 很关键的一步，当从上面滑动到下面时，坐标发生改变,需要把坐标重置到原点
           利用闭包的特性，可以直接访问鼠标按下的坐标原点
           x，y轴都需要同样的处理
           否则高速移动出现坐标不一致
        */
        selectionConfig.value.top = event.y;
        selectionConfig.value.height = evt.y - event.y;
      } else {
        selectionConfig.value.top = evt.y;
        selectionConfig.value.height = Math.abs(evt.y - event.y);
      }
    }
  };
  const mouseup = (evt: MouseEvent) => {
    selectionConfig.value.width = 0;
    selectionConfig.value.height = 0;
    selectionConfig.value.show = false;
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

const selectionStyle = computed(() => {
  return {
    left: selectionConfig.value.left / stageConfig.value.scale + "px",
    top: selectionConfig.value.top / stageConfig.value.scale + "px",
    width: selectionConfig.value.width / stageConfig.value.scale + "px",
    height: selectionConfig.value.height / stageConfig.value.scale + "px",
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
// 框选样式
.selection {
  border: 1px solid $primary;
  background-color: #006eff15;
  position: fixed;
}
</style>
