<template>
  <div class="layout-content w-100" @mousedown="mousedown" ref="parentDom">
    <div :left="offset.left" :top="offset.top" :style="style">
      <DragVue></DragVue>
    </div>
  </div>
</template>

<script setup lang="ts">
import { stageConfig } from "@/store/stage";
import { range } from "@/utils/utils";
import { computed, onMounted, ref } from "vue";
import DragVue from "../modules/container/DragVue.vue";

/**
 * todo: 鼠标按下,实现整个画布的拖拽逻辑
 *
 * */
const offset = ref({
  left: 0,
  top: 0,
  maxWidth: 0,
  minWidth: 0,
});
/**
 * todo: 当键盘按下的时候才能拖拽
 *
 * */

const canDrag = ref(false);
const parentDom = ref();

onMounted(() => {
  setChildCenter();
  const keydown = (e: KeyboardEvent) => {
    if (e.key == " ") {
      console.log("tre");
      canDrag.value = true;
    }
  };
  window.addEventListener("keydown", keydown);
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
  if (!canDrag.value) return;
  let ox = event.x - offset.value.left;
  let oy = event.y - offset.value.top;
  const mousemove = (evt: MouseEvent) => {
    offset.value.top = range(evt.y - oy, 0, innerHeight - stageConfig.value.h);
    offset.value.left = range(
      evt.x - ox,
      0,
      offset.value.maxWidth - stageConfig.value.w
    );
    // offset.value.left = evt.x - ox;
    // offset.value.top = evt.y - oy;
  };
  const mouseup = (evt: MouseEvent) => {
    window.removeEventListener("mouseup", mouseup);
    window.removeEventListener("mousemove", mousemove);
  };
  window.addEventListener("mousemove", mousemove);
  window.addEventListener("mouseup", mouseup);
};

const style = computed(() => {
  return {
    width: stageConfig.value.w + "px",
    height: stageConfig.value.h + "px",
    transform: `translate(${offset.value.left}px,${offset.value.top}px)`,
    backgroundColor: stageConfig.value.backgroundColor,
  };
});
</script>

<style lang="scss" scoped>
.layout-content {
  background-color: #f8f8f8;
  min-width: 750px;
  width: 100%;
}
</style>
