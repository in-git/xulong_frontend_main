<template>
  <div class="x-drag-header py-6 px-16">
    <div class="flex justify-between align-center" data-drag>
      <div>
        <x-icon v-if="icon" :name="icon"></x-icon>
        <span>{{ title }}</span>
      </div>
      <a-button size="mini" shape="circle" @click="close">
        <IconClose />
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
  import XIcon from '@/components/icons/index.vue';

  const props = defineProps({
    title: String,
    icon: String,
  });

  const emit = defineEmits(['onClose']);

  const close = () => {
    emit('onClose');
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
