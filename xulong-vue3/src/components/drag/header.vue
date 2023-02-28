<template>
  <div class="x-drag-header py-2">
    <div class="flex justify-between align-center" data-drag>
      <span class="text-12">{{ title }}</span>
      <x-icon bg pointer name="x-lg" @click="$emit('onClose')"></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
var props = defineProps({
  title: String,
});
</script>
<script lang="ts">
export default {
  name: "x-drag-header",
};
</script>

<style lang="scss" scoped>
.x-drag-header {
  background-color: #333;
  border-top-left-radius: $radius-small;
  border-top-right-radius: $radius-small;
  color: white;
}
</style>
