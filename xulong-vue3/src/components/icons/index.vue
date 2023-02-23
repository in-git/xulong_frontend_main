<template>
  <span
    class="components-icon align-center justify-center"
    :style="{ backgroundColor: bg }"
  >
    <i :class="[`bi-${name}`, klass]" :style="style"></i>
  </span>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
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
  bg: {
    type: String,
    default: "transparent",
  },
  rotate: {
    default: "0DEG",
    type: [String, Number],
  },
  disabled: Boolean,
});

const style = computed(() => {
  return {
    fontSize: props.size,
    color: props.color,
    transform: `rotate(${props.rotate}deg)`,
  };
});

const klass = computed(() => {
  return [
    `rotate-${props.rotate}`,
    filterBoolean(props.disabled, "icon-disabled"),
  ];
});
</script>
<script lang="ts">
export default {
  name: "x-icon",
};
</script>
<style lang="scss" scoped>
.components-icon {
  display: inline-flex;
  width: 24px;
  background-color: transparent;
  height: 24px;
  .rotate-45 i::before {
    transform: rotate(45deg);
  }
}
.icon-disabled {
  pointer-events: none;
  opacity: 0.5;
}
</style>
