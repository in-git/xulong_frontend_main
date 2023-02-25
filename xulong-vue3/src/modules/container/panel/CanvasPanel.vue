<template>
  <div class="canvas-panel" data-shape="canvas" @mousedown="mousedown">
    <canvas :width="stageConfig.w" :height="stageConfig.h" id="canvas-pen"></canvas>
  </div>
</template>

<script setup lang="ts">
import { stageConfig } from "@/store/static/stage";
import { computed, onMounted } from "vue";

function drawRect(ctx: CanvasRenderingContext2D, x: number, y: number) {
  ctx.save();
  ctx.beginPath();
  ctx.fillRect(x, y, 1, 1);
  ctx.closePath();
  ctx.restore();
}
function mousedown(de: MouseEvent) {
  var canvas = document.querySelector("#canvas-pen") as HTMLCanvasElement;
  const ctx = canvas.getContext("2d") as CanvasRenderingContext2D;
  function mouseup(ue: MouseEvent) {
    removeEventListener("mousemove", mousemove);
  }
  function mousemove(me: MouseEvent) {
    drawRect(ctx, me.offsetX/stageConfig.value.scale, me.offsetY/stageConfig.value.scale);
  }
  addEventListener("mousemove", mousemove);
  addEventListener("mouseup", mouseup);
}
const style = computed(() => {
  return {
    width: stageConfig.value.w + "px",
    height: stageConfig.value.h + "px",
    left: 0,
    top: 0,
  };
});
</script>

<style lang="scss" scoped>
.canvas-panel {
  position: absolute;
  z-index: 60;
}
</style>