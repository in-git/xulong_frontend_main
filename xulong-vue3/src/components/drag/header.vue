<template>
  <div class="x-drag-header">
    <div class="flex justify-between" data-drag>
      <span class="text-12">{{title }}</span>
      <x-icon pointer name="x-lg" @click="$emit('onClose')"></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
var props = defineProps({
  title: String,
});
</script>
<script  lang="ts">
export default {
  name: "x-drag-header",
};
</script>

<style lang="scss" scoped>
.x-drag-header {
  line-height: $header-height;
  line-height: $header-height;
  background-color: #333;
  border-top-left-radius: $radius-small;
  border-top-right-radius: $radius-small;
  color: white;
}
</style>