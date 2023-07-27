<template>
  <div :style="style" class="x-div">
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";


const props = defineProps({
  w: {
    type: String,
  },
  h: {
    type: String,
  },
  bg: {
    type: String,
  },
  minH: {
    type: String,
  },
});
const style = computed(() => {
  return {
    width: props.w,
    height: props.h,
    backgroundColor: props.bg,
    minHeight: props.minH,
  };
});
</script>

<style lang="scss" scoped>
.x-div {
  display: inline-block;
  vertical-align: middle;
  width: 100%;
}
</style>

<script lang="ts">
export default {
  name: "x-div",
};
</script>
