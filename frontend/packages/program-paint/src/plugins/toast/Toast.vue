<template>
  <div
    class="toast px-16 flex align-center"
    v-if="toastConfig.show"
    :class="klass"
  >
    <x-icon name="check-circle-fill" class="mr-2"></x-icon>
    <span> {{ toastConfig.message }}</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { toastConfig } from ".";

const klass = computed(() => {
  return [toastConfig.type];
});
</script>

<style lang="scss" scoped>
.toast {
  line-height: $item-height;
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 120;
  border-radius: $radius-small;
  box-shadow: $shadow;
}
.success {
  border: 1px solid $success;
  color: white;
  background-color: $success;
}
</style>
