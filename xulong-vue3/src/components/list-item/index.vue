<template>
  <div class="list-item flex-wrap align-center" :class="klass">
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
import { computed } from "vue";

const props = defineProps({
  disabled: Boolean,
  hasBorder: Boolean,
});
const klass = computed(() => {
  return [
    filterBoolean(props.disabled, "list-item-disabled"),
    filterBoolean(props.hasBorder, "list-item-border"),
  ];
});
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-list-item",
};
</script>

<style lang="scss" scoped>
.list-item {
  line-height: $item-height;
  font-size: 12px;
  flex-wrap: wrap;
  width: 100%;
  border: 1px solid transparent;
}
.list-item-disabled {
  opacity: 0.5;
  user-select: none;
  cursor: not-allowed;
  pointer-events: none !important;
}
.list-item-border {
  border-bottom: 1px solid #eee;
}
</style>
