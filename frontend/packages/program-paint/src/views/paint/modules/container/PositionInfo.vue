<template>
  <div class="shpae-position" :style="style">
    <div class="shape-info px-16">
      {{ Math.ceil(currentShape.w) }}x{{ Math.ceil(currentShape.h) }}
    </div>
  </div>
</template>

<script setup lang="ts">
  import { currentShape } from '@/data/bus/shapes';
  import { computed } from 'vue';

  const style = computed(() => {
    return {
      left: `${currentShape.value.x + currentShape.value.w / 2}px`,
      top: `${currentShape.value.y + currentShape.value.h}px`,
    };
  });
</script>

<style lang="scss" scoped>
  .shpae-position {
    position: absolute;
    left: 0;
    width: 100%;
    pointer-events: none;
    z-index: 10;
    top: 0;
    .shape-info {
      top: 100%;
      text-align: center;
      color: white;
      width: fit-content;
      transform: translateX(-50%) translateY(5px);
      zoom: 0.5;
      background-color: $primary;
      border-radius: 2px;
    }
  }
</style>
