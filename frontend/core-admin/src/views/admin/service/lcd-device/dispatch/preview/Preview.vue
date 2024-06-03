<template>
  <div class="preview flex-1">
    <a-card>
      <div class="flex justify-between align-center">
        <h3>{{ t["预览"] }}</h3>
        <a-button type="primary" :disabled="!currentTemplate" @click="bound">
          {{ t["下发"] }}
        </a-button>
      </div>
    </a-card>
    <a-card class="mt-12 text-center">
      <a-empty v-if="!previewImage"> </a-empty>
      <a-image v-else width="400px" :src="previewImage"></a-image>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { boundMedia, previewMedia } from "@/api/service/lcd-device/lcd-device";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { watch } from "vue";
import { dispatchModal, form } from "../../data/form";
import { currentTemplate, previewImage, productId } from "../data/data";

const t = translate("LCD设备");
const bound = async () => {
  if (!currentTemplate.value) return;
  await resp(boundMedia, {
    templateId: currentTemplate.value,
    mediaId: form.value.mediaId,
    goodsList: [
      {
        label: "a",
        value: productId.value ? productId.value[0] : ""
      }
    ]
  });
  dispatchModal.value = false;
};
const preview = async () => {
  if (!currentTemplate.value) return;
  const data = await previewMedia({
    templateId: currentTemplate.value,
    goodsList: [
      {
        label: "a",
        value: productId.value ? productId.value[0] : ""
      }
    ]
  });
  previewImage.value = data.data;
};

watch(
  [currentTemplate, productId],
  () => {
    if (!currentTemplate.value) return;
    preview();
  },
  {
    immediate: true,
    deep: true
  }
);
</script>

<style lang="scss" scoped></style>
