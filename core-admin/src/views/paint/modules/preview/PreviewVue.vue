<template>
  <div class="preview-container">
    <div v-draggable="true" class="preview">
      <div data-drag class="header px-4">
        <div class="text-bold">{{ t["预览"] }}</div>
        <a-button @click="showPreview = false">
          <icon-close />
        </a-button>
      </div>
      <div class="flex-1 w-full flex">
        <goods-list></goods-list>
        <preview-content />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import GoodsList from "@/views/paint/modules/preview/GoodsList.vue";
import PreviewContent from "@/views/paint/modules/preview/PreviewContent.vue";
import { showPreview } from "../../layout/bus";

const t = translate("模板模块");
</script>

<style lang="scss" scoped>
.preview-container {
  position: fixed;
  z-index: 200;
  pointer-events: none;

  @apply center left-0 top-0 w-screen h-screen flex-col;
  .header {
    background-color: #333;
    border-bottom: 1px solid #eee;
    line-height: 42px;
    color: white;
    @apply flex justify-between center;
  }
  .border-right {
    border-right: 1px solid #eee;
  }
}
.preview {
  pointer-events: initial;
  overflow: hidden;
  position: absolute;
  width: 1000px;
  height: 800px;
  border: 1px solid #eee;
  background-color: #f8f8f8;
  z-index: 60;
  box-shadow: 0 0 25px #8080801a;
  @apply flex flex-col;
}
</style>
