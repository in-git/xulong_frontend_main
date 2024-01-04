<template>
  <div class="auxiliaryLine absolute">
    <div class="horizontal" :style="horizontalStyle">
      <span class="text-12">{{
        Math.ceil(currentShape.x + currentShape.w / 2)
      }}</span>
    </div>
    <div class="vertical" :style="verticalStyle">
      <span>{{ Math.ceil(currentShape.y + currentShape.h / 2) }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { currentShape } from '@/data/bus/shapes';
  import { computed } from 'vue';

  const horizontalStyle = computed(() => {
    return {
      width: `${currentShape.value.x + currentShape.value.w / 2}px`,
      top: `${currentShape.value.y + currentShape.value.h / 2}px`,
      left: `${0}px`,
    };
  });

  const verticalStyle = computed(() => {
    return {
      height: `${currentShape.value.y + currentShape.value.h / 2}px`,
      top: `${0}px`,
      left: `${currentShape.value.x + currentShape.value.w / 2}px`,
    };
  });
</script>

<style lang="scss" scoped>
  .auxiliaryLine {
    z-index: 20;
    pointer-events: none;
    span {
      zoom: 0.5;
      color: #999;
      position: absolute;
      display: inline-block;
    }
    .horizontal {
      height: 1px;
      border-bottom: 1px dashed $primary;
      position: absolute;
      span {
        left: 50%;
      }
    }
    .vertical {
      position: absolute;
      width: 1px;
      border-left: 1px dashed $primary;
      span {
        top: 50%;
      }
    }
  }
</style>
