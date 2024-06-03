<template>
  <div class="canvas flex-1">
    <div class="toolbar flex justify-between">
      <div>画布</div>
      <div>
        <a-button type="primary">保存</a-button>
      </div>
    </div>
    <div class="container">
      <div class="parent" :style="{ width: `${parent.w}px`, height: `${parent.h}px` }">
        <draggable-resizable-vue
          v-for="item in componentList"
          :key="item.id"
          v-model:x="item.x"
          v-model:y="item.y"
          v-model:h="item.h"
          v-model:w="item.w"
          parent=".parent"
          @click="selectItem(item)"
        ></draggable-resizable-vue>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import DraggableResizableVue from "draggable-resizable-vue3";
import { ref } from "vue";
import { componentList, currentComponent } from "../data/data";
import { DragBox } from "../data/types";

const parent = ref({
  w: 600,
  h: 800
});

const selectItem = (item: DragBox) => {
  currentComponent.value = item;
};
</script>

<style lang="scss" scoped>
$hh: 42px;
.canvas {
  height: 100%;
  width: 100%;
}
.toolbar {
  height: $hh;
  line-height: $hh;
  padding: 0 8px;
  border: 1px solid #ddd;
  border-bottom: none;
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
}
</style>
