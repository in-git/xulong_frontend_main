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
  fontSize: String,
});

const style = computed(() => {
  return {
    fontSize: props.fontSize,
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
