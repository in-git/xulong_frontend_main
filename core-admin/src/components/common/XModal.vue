<template>
  <dialog class="x-modal" :open="visible">
    <slot></slot>
  </dialog>
</template>

<script setup lang="ts">
const visible = defineModel<boolean>();
</script>

<style lang="scss" scoped>
.x-modal {
  @apply fixed w-screen h-screen top-0 left-0 z-100 bg-white;
}
</style>
