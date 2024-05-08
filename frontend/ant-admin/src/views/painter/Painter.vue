<template>
  <div class="painter">
    <template v-if="isFinished">
      <PainterHead></PainterHead>
      <div class="flex container">
        <LeftSidebar></LeftSidebar>
        <PainterBody></PainterBody>
        <RightSidebar></RightSidebar>
      </div>
    </template>
    <template v-else>
      <CreatePainter></CreatePainter>
    </template>
  </div>
</template>

<script setup lang="ts">
import PainterBody from './body/PainterBody.vue';
import PainterHead from './head/PainterHead.vue';
import LeftSidebar from './left-side/LeftSide.vue';
import RightSidebar from './right-sidebar/RightSidebar.vue';

import CreatePainter from './create-painter/CreatePainter.vue';
import { isFinished } from './painter';

import './data/keyboard';
</script>

<style lang="scss" scoped>
.painter {
  height: 100vh;
  min-width: 1280px;
  overflow-y: hidden;
  user-select: none;
  box-sizing: border-box;
  .container {
    height: calc(100% - 48px);
  }
}
</style>
