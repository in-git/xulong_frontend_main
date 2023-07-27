<template>
  <div class="x-panel-fullscreen flex flex-s" :class="klass" :style="style">
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
import { computed } from "vue";
var props = defineProps({
  absolute: {
    default: true,
    type: Boolean,
  },
  fixed: Boolean,
  zIndex: Number,
});
const klass = computed(() => {
  return [
    filterBoolean(props.absolute, "absolute"),
    filterBoolean(props.fixed, "fixed"),
  ];
});
const style = computed(() => {
  return {
    zIndex: props.zIndex,
  };
});
</script>
<script lang="ts">

export default {
  name: "x-panel-fullscreen",
};
</script>

<style lang="scss" scoped>
.x-panel-fullscreen {
  background-color: #2020209d;
  width: 100vw;
  height: 100vh;
  backdrop-filter: blur(1px);
  top: 0;
  left: 0;
}
</style>
