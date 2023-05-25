<template>
  <div class="h-100 image-container relative flex-1">
    <div class="flex flex-col h-100 gr-2">
      <div class="w-100">
        <div class="flex justify-between container-header py-4 px-16">
          <div class="text-14 text-bold">{{ stageConfig.name }}</div>
          <div class="flex gc-4 text-999">
            <div class="text-12">{{ stageConfig.w }}x{{ stageConfig.h }}</div>
            <div class="text-12 tags">{{ tc[stageConfig.deviceColor] }}</div>
          </div>
        </div>
      </div>
      <div class="flex-1" v-loading="loading">
        <div class="w-100 h-100 flex flex-s">
          <img class="w-80 h-80" :src="previewImageSrc" />
        </div>
      </div>
    </div>
    <div class="preview-actions flex align-center justify-between gc-2">
      <div>
        <a-button size="mini" shape="circle" @click="previewImage">
          <IconRefresh />
        </a-button>
      </div>
      <div class="dispatch cursor-pointer px-16" @click="save">
        <span>{{ t["保存"] }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { onMounted, ref } from "vue";
import { previewTpl, saveTpl } from "@/api/service/template/template";
import { previewImageSrc } from "./bus";
import { Message } from "@arco-design/web-vue";
import translate from "@/hook/useTranslate";
const t = translate("模板模块");
const tc = translate("公共模块");
const loading = ref(true);
onMounted(() => {
  previewImage();
});
/**
 * todo: 保存
 *
 * */
const save = async () => {
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  const result = await saveTpl(params);
  if (result.code === 200) {
    stageConfig.value.id = result.data.templateId;
    Message.success(result.msg);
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
  max-height: 500px;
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
  .preview-actions {
    box-shadow: $shadow;
    height: 36px;
    line-height: 36px;
    background-color: white;
    width: 200px;
    position: absolute;
    bottom: 20px;
    left: 50%;
    transform: translate(-50%);
    z-index: 100;
    padding: 0 20px;
    transform: translateX(-50%);
    border-radius: 20px;
  }
  img {
    object-fit: contain;
  }
  .tags {
    background-color: #333;
    color: white;
    border-radius: 2px;
    padding: 0 12px;
  }
}
</style>
