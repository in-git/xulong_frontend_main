<template>
  <div class="preview flex-1 flex flex-col">
    <div class="pb-12">
      <div class="flex justify-between align-center">
        <h3>{{ t["预览"] }}</h3>
        <a-button type="primary" :disabled="!currentTemplate" @click="bound">
          {{ t["下发"] }}
        </a-button>
      </div>
    </div>
    <div class="preview-container flex-1">
      <CanvasContainer
        v-if="canvasConfig.id"
        v-model="currentComponent"
        :data="componentList"
        :width="canvasConfig.width!"
        :height="canvasConfig.height!"
        :background="canvasConfig.background"
        @update:model-value="selectItem"
      ></CanvasContainer>
      <a-empty v-else> </a-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { boundMedia, previewMedia } from "@/api/service/lcd-device/lcd-device";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { watch } from "vue";
import CanvasContainer from "../../../theme/board/canvas/CanvasContainer.vue";
import { DragBox } from "../../../theme/board/data/types";
import { dispatchModal, form } from "../../data/form";
import {
  canvasConfig,
  componentList,
  currentComponent,
  currentTemplate,
  previewImage,
  productId
} from "../data/data";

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

const selectItem = (item: DragBox) => {
  currentComponent.value = item;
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

<style lang="scss" scoped>
.preview {
  border: 1px solid #ddd;
  padding: 12px;
}
.review-container {
  height: 100%;
  margin-top: 12px;
  border-bottom: 1px solid #ddd;
}
</style>
