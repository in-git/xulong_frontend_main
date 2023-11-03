<template>
  <div class="inline-flex">
    <x-icon :name="value ? on : off" value :size="size"></x-icon>
  </div>
</template>

<script setup lang="ts">
  defineProps({
    on: String,
    off: String,
    value: Boolean,
    size: String,
  });
</script>

<script lang="ts">
  export default {
    name: 'XSwitchIcon',
  };
</script>

<style lang="scss" scoped></style>
