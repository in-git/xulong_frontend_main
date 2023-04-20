<template>
  <div class="h-100 image-container relative">
    <div class="flex-1 flex flex-col h-100 px-16 gr-2">
      <div class="w-100">
        <div class="flex justify-between container-header py-4 px-16">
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
            <a-button size="mini" shape="circle" @click="previewImage">
              <IconRefresh />
            </a-button>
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
import { addTpl, previewTpl, saveTpl } from "@/api/service/template/template";
import { previewImageSrc } from "./bus";
import { Message } from "@arco-design/web-vue";

const loading = ref(true);
onMounted(() => {
  previewImage();
});
/**
 * todo: 保存
 *
 * */
const save = async () => {
  /* 保存 */
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  if (stageConfig.value.templateId) {
    const result = await saveTpl(params);
    if (result.code === 200) {
      Message.success("操作成功");
    }
  } else {
    const result = await addTpl(params);
    if (result.code === 200) {
      Message.success("操作成功");
    }
  }
  /* 添加 */
};
/**
 * todo: 生成预览
 *
 * */
const previewImage = async () => {
  loading.value = true;
  const result = await previewTpl({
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
