<template>
  <div v-if="!!themForm.width && !!themForm.height" class="canvas flex-1">
    <CanvasContainer
      v-model="currentComponent"
      v-model:scale="themForm.scale"
      :data="componentList"
      :width="themForm.width"
      :height="themForm.height"
      :background="themForm.background"
      edit
    ></CanvasContainer>
  </div>
</template>

<script setup lang="ts">
import { themForm } from "../../data/form";
import { componentList, currentComponent } from "../data/data";
import CanvasContainer from "./CanvasContainer.vue";
</script>

<style lang="scss" scoped>
$hh: 42px;

.canvas {
  height: 100%;
  width: 100%;
}

.parent {
  border: 1px dashed #ddd;
  height: calc(100% - $hh);
  width: 100%;
}

.container {
  width: 100%;
  height: calc(100% - $hh);
  border: 1px solid #ddd;
  display: flex;
  justify-content: center;
  align-items: center;
  background-size: cover;
  background-position: center;
}

.drv-draggable {
  overflow: hidden;
}
</style>
