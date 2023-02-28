<template>
  <div class="h-100 image-container relative">
    <div class="flex-1 flex flex-col h-100 px-2 gr-2">
      <div class="w-100">
        <div class="flex justify-between container-header py-2 px-4">
          <div class="text-14">{{ stageConfig.name }}</div>
          <div class="flex gc-4 text-999">
            <div class="text-12">{{ stageConfig.templateResolution }}</div>
            <div class="text-12 tags">{{ stageConfig.deviceColor }}</div>
          </div>
        </div>
      </div>
      <div class="image flex-1 flex flex-s px-4 mb-2" v-loading="loading">
        <div>
          <img :src="previewImage" alt="" />
        </div>
        <div class="preview-actions flex align-center justify-between gc-2">
          <div>
            <x-icon name="save" pointer bg></x-icon>
          </div>
          <div class="dispatch cursor-pointer px-4">保存</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { shapeList } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { onMounted, ref } from "vue";
import { previewTpl } from "@/api/service/template";

const loading = ref(true);
const previewImage = ref();
onMounted(async () => {
  loading.value = true;
  var result = await previewTpl({
    stage: stageConfig.value,
    templateList: shapeList.value,
  });
  previewImage.value = result.data;
  loading.value = false;


});
</script>

<style lang="scss" scoped>
.image-container {
  background-color: #f8f8f8;
  color: black;
  .container-header {
    background-color: white;
    line-height: 24px;
  }
  .dispatch {
    background-color: $primary;
    border-radius: 4px;
    text-align: center;
    color: white;
    height: 24px;
    line-height: 24px;
  }
  .image {
    width: 100%;
    border: 1px solid #eee;
    background-color: #eee;
    position: relative;
    img {
      width: 100%;
      height: 100%;
    }
  }
  .preview-actions {
    height: 36px;
    line-height: 36px;
    background-color: white;
    width: 200px;
    position: absolute;
    bottom: 20px;
    left: 50%;
    padding: 0 20px;
    transform: translateX(-50%);
    border-radius: 20px;
  }
  .tags {
    background-color: #333;
    color: white;
    border-radius: 2px;
    padding: 0 12px;
  }
}
</style>
