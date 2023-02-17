<template>
  <div :style="style" class="conatiner-canvas">

    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { stageConfig } from "@/store/stage";
import { computed, ref } from "vue";

/**
 * todo: 自定义属性
 *
 * */
const props = defineProps({
  left: {
    type: Number,
    default: 0,
  },
  top: {
    type: Number,
    default: 0,
  },
});
const style = computed(() => {
  return {
    width: stageConfig.value.w + "px",
    height: stageConfig.value.h + "px",
    transform: `translate(${props.left}px,${props.top}px)`,
    backgroundColor: stageConfig.value.backgroundColor,
  };
});
</script>

<style lang="scss" scoped>
.conatiner-canvas {
  box-shadow: 0 0 25px #acacac27;
}
</style>
