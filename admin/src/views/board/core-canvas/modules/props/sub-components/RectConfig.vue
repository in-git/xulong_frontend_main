<template>
  <div>
    <a-space fill direction="vertical">
      <a-space class="flex justify-between px-4" fill>
        <div class="text-nowrap">背景颜色</div>
        <color-picker v-model:value="currentShape.bgcolor"></color-picker>
      </a-space>
      <a-space class="flex justify-between px-4" fill>
        <div class="text-nowrap">边框颜色</div>
        <color-picker v-model:value="currentShape.borderColor"></color-picker>
      </a-space>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from '../../../data/shapes';
</script>

<style lang="scss" scoped></style>
