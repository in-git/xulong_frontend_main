<template>
  <span class="components-icon">
    <i :class="[`bi-${name}`]" :style="style"></i>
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
});

const style = computed(() => {
  return {
    fontSize: props.size,
    color: props.color,
  };
});
</script>
<script lang="ts">
export default {
  name: "x-icon",
};
</script>
<style lang="scss" scoped>
.components-icon {
}
</style>
