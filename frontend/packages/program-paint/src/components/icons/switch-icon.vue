<template>
  <div class="inline-flex">
    <x-icon :name="value ? on : off" value :size="size"></x-icon>
  </div>
</template>

<script setup lang="ts">
const props = defineProps({
  on: String,
  off: String,
  value: Boolean,
  size: String,
});
</script>
<script lang="ts">
export default {
  name: "x-switch-icon",
};
</script>

<style lang="scss" scoped></style>
