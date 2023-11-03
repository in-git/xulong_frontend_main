<template>
  <div class="inline-flex">
    <x-icon :name="value ? on : off" value :size="size"></x-icon>
  </div>
</template>

<script setup lang="ts">
  import XIcon from '@/components/icons/index.vue';

  defineProps({
    on: String,
    off: String,
    value: Boolean,
    size: String,
  });
</script>

<style lang="scss" scoped></style>
