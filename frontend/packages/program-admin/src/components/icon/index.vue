<template>
  <span>
    <i :class="[`bi bi-${icon}`]"></i>
  </span>
</template>

<script setup lang="ts">
const props = defineProps({
  icon: String
});
</script>

<script lang="ts">
export default {
  name: "x-icon"
};
</script>

<style lang="scss" scoped></style>
