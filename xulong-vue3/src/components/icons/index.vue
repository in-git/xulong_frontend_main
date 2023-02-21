<template>
  <span class="components-icon">
    <i :class="[`bi-${name}`, klass]" :style="style"></i>
  </span>
</template>

<script setup lang="ts">
import { computed } from "vue";

/**
 * todo:
 *    name:对应图标名字
 *
 * */
const props = defineProps({
  name: String,
  size: String,
  color: String,
  nonActiveColor: String,
  bg: String,
  rotate: {
    default: "0DEG",
    type: [String,Number],
  },
});

const style = computed(() => {
  return {
    fontSize: props.size,
    color: props.color,
    transform: `rotate(${props.rotate}deg)`,
  };
});

const klass = computed(() => {
  return [`rotate-${props.rotate}`];
});
</script>
<script lang="ts">
export default {
  name: "x-icon",
};
</script>
<style lang="scss" scoped>
.components-icon {
  .rotate-45::before {
    transform: rotate(45deg);
  }
}
</style>
