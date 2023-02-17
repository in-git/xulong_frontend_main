<template>
  <div class="layout-content" @mousedown="mousedown" :style="style">
    <DragVue></DragVue>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import DragVue from "../modules/container/DragVue.vue";

/**
 * todo: 鼠标按下,实现整个画布的拖拽逻辑
 *
 * */
const offset = ref({
  left: 0,
  top: 0,
});

const style = computed(() => {
  return {
    transform: `translate(${offset.value.left}px,${offset.value.top}px)`,
  };
});
const mousedown = () => {
  const mousemove = () => {};
  window.addEventListener("mousemove", mousemove);
};
</script>

<style lang="scss" scoped>
.layout-content {
  background-color: #f8f8f8;
  min-width: 750px;
  width: 100%;
}
</style>
