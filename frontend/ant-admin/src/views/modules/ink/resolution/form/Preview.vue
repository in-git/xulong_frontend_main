<template>
  <div class="resolution-preview flex flex-s">
    <div :style="style" class="image relative">
      <div class="width">{{ width }}px</div>
      <div class="height">{{ height }}px</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { CSSProperties } from 'vue';

const props = defineProps<{
  width: number;
  height: number;
}>();

const style: CSSProperties = {
  width: props.width + 'px',
  height: props.height + 'px',
};
</script>

<style lang="scss" scoped>
.resolution-preview {
  background: white;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: var(--radius);
  max-height: 200px;
  overflow: auto;
  .image {
    background: #eee;
  }
  %line {
    position: absolute;
    text-align: center;
    color: #999;
    line-height: 24px;
  }
  .width {
    height: fit-content;
    bottom: 0;
    left: 0;
    width: 100%;
    @extend %line;
  }
  .height {
    height: 100%;
    left: 0;
    top: 0;
    writing-mode: vertical-rl;
    @extend %line;
  }
}
</style>
