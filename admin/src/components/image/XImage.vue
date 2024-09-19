<template>
  <a-image v-bind="$attrs" :fallback="failure"></a-image>
</template>

<script setup lang="ts">
import failure from '@/assets/image/failure.png';
</script>

<style lang="scss" scoped></style>
