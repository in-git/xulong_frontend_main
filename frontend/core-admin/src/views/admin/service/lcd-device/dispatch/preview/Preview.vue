<template>
  <div class="preview flex-1">
    <a-card>
      <div class="flex justify-between align-center">
        <h3>预览</h3>
        <a-button type="primary" :disabled="!currentTemplate || !productId" @click="preview"
          >预览</a-button
        >
      </div>
    </a-card>
    <a-card class="mt-12 text-center">
      <a-empty v-if="!previewImage"> </a-empty>
      <a-image v-else :src="previewImage"></a-image>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { previewMedia } from "@/api/service/lcd-device/lcd-device";
import { currentTemplate, previewImage, productId } from "../data/data";

const preview = async () => {
  const data = await previewMedia({
    templateId: currentTemplate.value!.templateId!,
    goodsList: [
      {
        label: "a",
        value: productId.value![0]
      }
    ]
  });
  previewImage.value = data.data;
};
</script>

<style lang="scss" scoped></style>
