<template>
  <div class="painter">
    <PainterHead></PainterHead>
    <div class="flex container">
      <LeftSidebar></LeftSidebar>
      <PainterBody></PainterBody>
      <RightSidebar></RightSidebar>
    </div>
  </div>
</template>

<script setup lang="ts">
import PainterBody from './body/PainterBody.vue';
import PainterHead from './head/PainterHead.vue';
import LeftSidebar from './left-side/LeftSide.vue';
import RightSidebar from './right-sidebar/RightSidebar.vue';
</script>

<style lang="scss" scoped>
.painter {
  height: 100vh;
  min-width: 1280px;
  overflow-y: hidden;
  .container {
    height: calc(100% - 48px);
  }
}
</style>
