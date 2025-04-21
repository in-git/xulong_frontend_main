<template>
  <div class="flex flex-col flex-1">
    <div class="container-header">
      <div class="flex items-center">
        <div>
          {{ t["模板名称"] }} <a-tag>{{ stageConfig.name }}</a-tag>
        </div>
        <div>
          {{ t["模板尺寸"] }}
          <a-tag>{{ stageConfig.w }}x{{ stageConfig.h }}</a-tag>
        </div>
        <div>
          {{ t["模板颜色"] }}
          <a-tag>
            {{ deviceColorList[stageConfig.deviceColor]?.label || tc[stageConfig.deviceColor] }}
          </a-tag>
        </div>
        <div>
          {{ t["绑定数量"] }}
          <a-tag>{{ number }}</a-tag>
        </div>
      </div>
      <div class="flex gap-2 items-center">
        <a-button @click="previewImage">
          <IconRefresh />
        </a-button>
      </div>
    </div>
    <div class="image-container" ref="elRef">
      <div :style="{ scale }">
        <img :src="previewImageSrc" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getBoundCount, previewTpl } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";
import { deviceColorList } from "@/data/system/selection";

import { previewImageSrc } from "./bus";

const elRef = ref<HTMLElement>();
const t = translate("模板模块");
const tc = translate("公共模块");
const loading = ref(true);
const number = ref(0);

const scale = ref(1);
let wheelEvent: any = null;
/**
 * 注释: 生成预览
 *
 * */
const previewImage = async () => {
  loading.value = true;
  stageConfig.value.components = [];
  const result = await previewTpl({
    stage: stageConfig.value,
    // templateList: currentStage.value.components,
    templateList: []
  });
  previewImageSrc.value = result.data;
  loading.value = false;
};

const onWheel = (e: WheelEvent) => {
  e.preventDefault();
  if (e.deltaY > 0) {
    scale.value += 0.05;
  } else {
    scale.value -= 0.05;
  }
};
onMounted(async () => {
  const templateId = stageConfig.value.id;
  if (templateId) {
    const result = await getBoundCount(templateId);
    number.value = parseInt(result.data, 10);
  }
  previewImage();
  nextTick(() => {
    elRef.value?.addEventListener("wheel", onWheel, { passive: false });
  });
});

onUnmounted(() => {
  elRef.value?.removeEventListener("wheel", onWheel);
});
</script>

<style lang="scss" scoped>
.container-header {
  @apply h-[42px] w-full px-4 gap-2 flex justify-between bg-white;
}
.image-container {
  @apply flex-1 overflow-auto center;
  height: calc(100% - 42px);
}
</style>
