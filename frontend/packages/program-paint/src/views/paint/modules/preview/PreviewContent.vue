<template>
  <div class="h-100 image-container relative">
    <div class="flex-1 flex flex-col h-100 px-16 gr-2">
      <div class="w-100">
        <div class="flex justify-between container-header py-2 px-16">
          <div class="text-14 text-bold">{{ stageConfig.name }}</div>
          <div class="flex gc-4 text-999">
            <div class="text-12">{{ stageConfig.w }}x{{ stageConfig.h }}</div>
            <div class="text-12 tags">{{ stageConfig.deviceColor }}</div>
          </div>
        </div>
      </div>
      <div class="image flex flex-s px-16 mb-2" v-loading="loading">
        <img :src="previewImageSrc" alt="" />
        <div class="preview-actions flex align-center justify-between gc-2">
          <div>
            <!-- <span v-tooltip.top="''">
              <x-icon
                name="arrow-repeat"
                pointer
                bg
                color="var(--pink)"

              ></x-icon>
            </span> -->
            <x-button text @click="previewImage" color="#999">
              重新生成
            </x-button>
          </div>
          <div class="dispatch cursor-pointer px-16" @click="save">保存</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { onMounted, ref } from "vue";
import { previewTpl, saveTpl } from "@/api/service/template/template";
import { toast } from "@/plugins/toast";
import { previewImageSrc } from "./bus";

const loading = ref(true);
onMounted(() => {
  previewImage();
});
/**
 * todo: 保存
 *
 * */
const save = async () => {
  var result = await saveTpl({
    stage: stageConfig.value,
    templateList: shapeList.value,
  });
  if (result.code === 200) {
    toast("成功添加");
  }
};
/**
 * todo: 生成预览
 *
 * */
const previewImage = async () => {
  loading.value = true;
  var result = await previewTpl({
    stage: stageConfig.value,
    templateList: shapeList.value,
  });
  previewImageSrc.value = result.data;
  loading.value = false;
};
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
    height: calc(100% - 94px);
    img {
      width: 100%;
      object-fit: cover;
    }
  }
  .preview-actions {
    box-shadow: $shadow;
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
