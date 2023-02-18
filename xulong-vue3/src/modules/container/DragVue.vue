<template>
  <div class="drag-parent relative w-100 h-100">
    <div id="container"></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from "vue";
import { currentLayer, currentStage, currentTransformer } from "@/store/shapes";
import { stageConfig } from "@/store/stage";
import Konva from "konva";
onMounted(() => {
  currentStage.value = new Konva.Stage({
    container: "container",
    width: stageConfig.value.w,
    height: stageConfig.value.h,
  });
  currentStage.value.on("dragmove", (e) => {
    var target = e.target;
  });
  currentLayer.value = new Konva.Layer();
  currentTransformer.value = new Konva.Transformer();
  currentStage.value.add(currentLayer.value);
  currentLayer.value.add(currentTransformer.value);
});

/**
 * todo: 鼠标按下事件，准备拖拽生成图形
 *
 * */
const mousedown = () => {};
onMounted(() => {
  addEventListener("mousedown", mousedown);
});

onUnmounted(() => {
  addEventListener("mousedown", mousedown);
});
</script>

<style></style>
