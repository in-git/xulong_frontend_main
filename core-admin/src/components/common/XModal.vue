<template>
  <dialog class="x-modal" :open="visible" :class="[size]">
    <slot></slot>
  </dialog>
</template>

<script setup lang="ts">
const visible = defineModel<boolean>();

withDefaults(
  defineProps<{
    size?: "fullscreen" | "large";
  }>(),
  {
    size: "fullscreen"
  }
);
</script>

<style lang="scss" scoped>
.x-modal {
  @apply fixed  z-100 bg-white;
}
.fullscreen {
  @apply w-screen h-screen top-0 left-0;
}
.large {
  @apply w-[90vw] h-[90vh] left-[5vw] top-[5vh];
  box-shadow: 0 0 120px 100px rgba(32, 32, 32, 0.842);
}
</style>
