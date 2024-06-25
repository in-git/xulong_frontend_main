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
        v-model:scale="canvasConfig.scale"
        :data="componentList"
        :width="canvasConfig.width!"
        :height="canvasConfig.height!"
        :background="canvasConfig.background"
        @update:model-value="selectItem"
      ></CanvasContainer>
      <a-card v-else>
        <a-empty> </a-empty>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { previewTheme } from "@/api/service/theme/theme";
import translate from "@/hook/useTranslate";
import { downloadText } from "@/utils/utils";
import { watch } from "vue";
import CanvasContainer from "../../../theme/board/canvas/CanvasContainer.vue";
import { DragBox } from "../../../theme/board/data/types";
import { form } from "../../data/form";
import {
  canvasConfig,
  componentList,
  currentComponent,
  currentTemplate,
  previewToggle,
  selectedProductIds
} from "../data/data";

const t = translate("LCD设备");
const bound = async () => {
  const data = {
    themeId: currentTemplate.value,
    mediaId: form.value.mediaId,
    components: componentList.value.map((e) => {
      return {
        productId: e.productIds,
        templateId: e.templateId
      };
    })
  };
  downloadText(JSON.stringify(data, null, 2), "预览+商品.json");
};

const selectItem = (item: DragBox) => {
  selectedProductIds.value = item.productIds;
  currentComponent.value = item;
};

const preview = async () => {
  const { data } = await previewTheme(
    selectedProductIds.value[0],
    currentComponent.value.templateId
  );
  currentComponent.value.imageSrc = data;
};

watch(previewToggle, () => {
  preview();
});
</script>

<style lang="scss" scoped>
.preview {
  border: 1px solid #ddd;
  padding: 12px;
}
.preview-container {
  height: calc(100% - 52px);
  margin-top: 12px;
  border-bottom: 1px solid #ddd;
}
</style>
