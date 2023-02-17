<template>
  <div class="drag-parent relative">
    <Vue3DraggableResizable
      :handles="item.handles"
      :id="item.id"
      v-for="item in shapeList"
      :initW="item.initW"
      :initH="item.initH"
      v-model:x="item.x"
      v-model:y="item.y"
      v-model:w="item.w"
      v-model:h="item.h"
      v-model:active="item.active"
      v-model:draggable="item.draggable"
      v-model:resizable="item.resizable"
      v-model:disabled-h="item.disabledH"
      :lock-aspect-ratio="item.lockAspectRatio"
      :class-name-active="item.classNameActive"
      :class-name-draggable="item.classNameDraggable"
      :class-name-handle="item.classNameHandle"
      :class-name-dragging="item.classNameDragging"
      :class-name-resizable="item.classNameResizable"
      :class-name-resizing="item.classNameResizing"
    >
      This is a test example
    </Vue3DraggableResizable>
  </div>
</template>

<script setup lang="ts">
import "vue3-draggable-resizable/dist/Vue3DraggableResizable.css";
import Vue3DraggableResizable from "vue3-draggable-resizable";
import { onMounted, onUnmounted, ref } from "vue";
import { IShapeEvent } from "../../interface/IShape";
import { shapeList } from "@/store/shapes";

let config = ref<IShapeEvent>();

/**
 * todo: 鼠标按下事件，准备拖拽生成图形
 *
 * */
const mousedown = ()=>{

}
onMounted(()=>{
  addEventListener("mousedown",mousedown)
})

onUnmounted(()=>{
  addEventListener("mousedown",mousedown)
})

</script>

<style></style>
