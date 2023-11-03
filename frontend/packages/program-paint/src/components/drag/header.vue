<template>
  <div class="x-drag-header py-6 px-16">
    <div class="flex justify-between align-center" data-drag>
      <div>
        <x-icon v-if="icon" :name="icon"></x-icon>
        <span>{{ title }}</span>
      </div>
      <a-button size="mini" shape="circle" @click="$emit('onClose')">
        <IconClose />
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
  const props = defineProps({
    title: String,
    icon: String,
  });
</script>

<script lang="ts">
  export default {
    name: 'XDragHeader',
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
