<template>
  <div class="preview-container flex flex-s">
    <div class="preview flex flex-col" v-draggable="true">
      <div data-drag class="px-4 flex justify-between align-center header">
        <div class="text-bold">预览界面</div>
        <x-icon
          name="x-lg"
          class="cursor-pointer"
          @click="showPreview = false"
        ></x-icon>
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
import { previewTpl } from "@/api/service/template";
import GoodsList from "@/modules/preview/GoodsList.vue";
import PreviewContent from "@/modules/preview/PreviewContent.vue";
import { shapeList } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { onMounted } from "vue";
import { showPreview } from "./bus";



onMounted(async () => {
  var result = await previewTpl({
      stage: stageConfig.value,
      templateList: shapeList.value,
    });

});
</script>

<style lang="scss" scoped>
.preview-container {
  position: fixed;
  width: 100vw;
  height: 100vh;
  z-index: 30;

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
