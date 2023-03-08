<template>
  <span :class="[spanKlass, 'x-icon']">
    <i :class="[`bi bi-${icon}`]"></i>
  </span>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";

const props = defineProps({
  icon: String,
  button: Boolean,
  bg: Boolean,
  size: {
    default: "16px",
    type: String
  }
});
const spanKlass = computed(() => {
  return [
    filterBoolean(props.button, "icon-button"),
     filterBoolean(props.bg, "icon-bg")
    ];
});
</script>

<script lang="ts">
export default {
  name: "x-icon"
};
</script>

<style lang="scss" scoped>
.x-icon {
  width: v-bind(size);
  height: v-bind(size);
}
.icon-bg {
  background-color: #aaa;
  &:hover {
    background-color: #bbb;
  }
}
.icon-button {
  width: 32px;
  height: 32px;
  display: inline-flex;

  border: 1px solid #eee;
  justify-content: center;
  border-radius: 50%;
  align-items: center;
  cursor: pointer;

  .bi::before {
    color: #666;
    font-size: 16px;
  }
}
</style>
