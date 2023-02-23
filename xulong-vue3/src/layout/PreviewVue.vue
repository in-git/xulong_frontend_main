<template>
  <div class="preview-container flex flex-s">
    <div class="preview flex flex-col" v-draggable="true">
      <div data-drag class="py-2 px-4 flex justify-between align-center header">
        <div class="text-bold">预览界面</div>
        <x-icon name="x-lg" class="cursor-pointer" @click="showPreview=false"></x-icon>
      </div>
      <div class="flex-1 h-100 flex gc-1">
        <div class="h-100 border-right">
          <goods-list></goods-list>
        </div>
        <preview-content class="flex-1" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import GoodsList from "@/modules/preview/GoodsList.vue";
import PreviewContent from "@/modules/preview/PreviewContent.vue";
import { showPreview } from "./bus";
</script>
<script lang="ts">
</script>

<style lang="scss" scoped>
.preview-container {
  position: fixed;
  width: 100vw;
  height: 100vh;
  z-index: 30;
  color: white;
  pointer-events: none;
  top: 0;
  left: 0;
  .header {
    background-color: #2c2c2c;
    border-bottom: 1px solid #eee;
    &:hover {
      background-color: #3f3f3f;
    }
  }
  .border-right {
    border-right: 1px solid #eee;
  }
}
.preview {
  pointer-events: initial;
  overflow: hidden;
  position: absolute;
  width: 800px;
  height: 500px;
  border: 1px solid #eee;
  background-color: #eee;
  z-index: 60;
  border-radius: 10px;
  box-shadow: 0 0 25px #8080801a;
}
</style>