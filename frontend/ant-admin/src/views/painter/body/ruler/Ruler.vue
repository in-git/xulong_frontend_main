<template>
  <div class="ruler">
    <SketchRule
      :scale="scale"
      :width="width"
      :height="height"
      :startX="startX"
      :startY="startY"
      :lines="lines"
    ></SketchRule>
  </div>
</template>

<script setup lang="ts">
import { SketchRule } from 'vue3-sketch-ruler';
import 'vue3-sketch-ruler/lib/style.css';

const scale = ref(1);
const startX = ref(0);
const lines = ref();
const startY = ref(0);
const height = ref(0);
const width = ref(0);

nextTick(() => {
  const parent = document.getElementById('painter-parent');
  const domRect = parent?.getBoundingClientRect();
  if (domRect) {
    width.value = domRect.width;
    height.value = domRect.height;
  }
});
</script>

<style lang="scss" scoped>
.ruler {
  position: absolute;
  top: 42px;
}
</style>
