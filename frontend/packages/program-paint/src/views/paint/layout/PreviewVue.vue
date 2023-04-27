<template>
  <div class="preview-container flex flex-s">
    <div class="preview flex flex-col" v-draggable="true">
      <div data-drag class="px-16 flex justify-between align-center header">
        <div class="text-bold">{{ t["预览"] }}</div>
        <a-button size="mini" @click="showPreview = false" shape="circle">
          <icon-close />
        </a-button>
      </div>
      <div class="flex-1 h-100 flex gc-4">
        <div class="h-100 border-right">
          <goods-list></goods-list>
        </div>
        <preview-content class="flex-1" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import GoodsList from "@/views/paint/modules/preview/GoodsList.vue";
import PreviewContent from "@/views/paint/modules/preview/PreviewContent.vue";
import { showPreview } from "./bus";
import translate from "@/hook/useTranslate";
const t = translate("模板模块");
</script>

<style lang="scss" scoped>
.preview-container {
  position: fixed;
  width: 100vw;
  height: 100vh;
  z-index: 50;

  pointer-events: none;
  top: 0;
  left: 0;
  .header {
    background-color: #333;
    border-bottom: 1px solid #eee;
    line-height: 42px;
    color: white;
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
  background-color: #f8f8f8;
  z-index: 60;
  border-radius: $radius-small;
  box-shadow: 0 0 25px #8080801a;
}
</style>
