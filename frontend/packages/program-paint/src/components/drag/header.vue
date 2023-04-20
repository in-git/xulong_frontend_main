<template>
  <div class="x-drag-header py-6 px-16">
    <div class="flex justify-between align-center" data-drag>
      <div>
        <x-icon :name="icon" v-if="icon"></x-icon>
        <span>{{ title }}</span>
      </div>
      <a-button size="mini" @click="$emit('onClose')" shape="circle">
        <IconClose />
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
var props = defineProps({
  title: String,
  icon: String,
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
