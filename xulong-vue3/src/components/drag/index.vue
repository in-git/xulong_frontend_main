<template>
  <div class="x-drag h-100 w-100" v-draggable="true" data-shape="drag">
    <DragHeader class="px-2" v-bind="$attrs" :title="title"></DragHeader>
    <div class="drag-content">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import DragHeader from "./header.vue";
var props = defineProps({
  title: String,
});
</script>
<script  lang="ts">
export default {
  name: "x-drag",
};
</script>

<style lang="scss" scoped>
.x-drag {
  position: absolute;
  box-shadow: 0 0 25px #80808065;
  border-radius: $radius-small;
  background-color: white;
  .drag-content {
    border-bottom-left-radius: $radius-small;
    border-bottom-right-radius: $radius-small;
    height: calc(100% - $header-height);
  }
}
</style>