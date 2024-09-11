<template>
  <a-card class="canvas flex-1" :body-style="{ height: '100%', padding: '0' }">
    <div class="h-[100%] flex flex-col w-[100%] px-4">
      <div class="flex justify-between head p-4 items-center font-bold text-[1.5rem]">
        <div>预览图</div>
        <div>
          <a-button-group
            :disabled="!distributionConfig.templateId || !distributionConfig.productId"
          >
            <a-button @click="previewImage">预览</a-button>
            <a-button type="primary">下发</a-button>
          </a-button-group>
        </div>
      </div>
      <div class="flex flex-1 justify-center items-center w-[100%]">
        <a-steps
          direction="vertical"
          :current="currentStep"
          :items="distributionSteps"
          v-if="!distributionConfig.tagId || !distributionConfig.templateId"
        ></a-steps>
        <div class="preview w-[100%] h-[100%] flex justify-center items-center" v-else>
          <a-image :src="imageSrc" />
        </div>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { preview, saveAndSend } from '@/api/modules/esl/priceTag';
import { distributionSteps, currentStep, distributionConfig } from '../data/data';
const imageSrc = ref();

const previewImage = async () => {
  if (!distributionConfig.value.productId || !distributionConfig.value.templateId) return;
  const { data } = await preview({
    goodsList: [],
    templateId: distributionConfig.value.templateId,
    tagCode: distributionConfig.value.tagId,
  });
  imageSrc.value = data.data;
};
watch(
  distributionConfig,
  () => {
    previewImage();
  },
  { immediate: true, deep: true },
);
</script>

<style lang="scss" scoped>
.canvas {
  box-shadow: none;
  border-radius: 0;
  border-top: none;
  border-bottom: none;
  min-width: 30vw;
  .head {
    border-bottom: 1px solid var(--border-color);
  }
}
.preview {
  background: var(--background-color);
}
</style>
